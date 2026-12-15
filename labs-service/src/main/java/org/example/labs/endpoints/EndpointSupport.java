package org.example.labs.endpoints;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.example.labs.exceptions.DisciplineInUseException;
import org.example.labs.exceptions.DisciplineNotExistsException;
import org.example.labs.exceptions.InvalidIdException;
import org.example.labs.exceptions.InvalidSearchException;
import org.example.labs.soap.contract.LabsErrorDetail;
import org.example.labs.soap.contract.LabsFaultMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;

final class EndpointSupport {

    private static final Logger LOG = LoggerFactory.getLogger(EndpointSupport.class);
    private final Validator validator;

    EndpointSupport(Validator validator) {
        this.validator = validator;
    }

    <T> T validated(T request) {
        if (request == null) {
            throw new InvalidSearchException("Укажите тело запроса");
        }

        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new InvalidSearchException(message);
        }
        return request;
    }

    <T> T invoke(Supplier<T> operation) throws LabsFaultMessage {
        try {
            return operation.get();
        } catch (InvalidIdException | InvalidSearchException
                 | DisciplineNotExistsException | DisciplineInUseException e) {
            throw fault(400, e.getMessage());
        } catch (EntityNotFoundException e) {
            throw fault(404, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw fault(409, "Операция нарушает целостность данных");
        } catch (ResponseStatusException e) {
            throw fault(e.getStatusCode().value(), e.getReason());
        } catch (RuntimeException e) {
            LOG.error("Ошибка SOAP-операции Labs", e);
            throw fault(500, "Внутренняя ошибка сервера");
        }
    }

    private LabsFaultMessage fault(int status, String message) {
        String description = message == null ? "Ошибка выполнения операции" : message;
        var detail = new LabsErrorDetail();
        detail.setStatus(status);
        detail.setMessage(description);
        return new LabsFaultMessage(description, detail);
    }
}
