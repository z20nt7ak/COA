package org.example.labs.endpoints;

import jakarta.jws.WebService;
import jakarta.validation.Validator;
import org.apache.cxf.annotations.SchemaValidation;
import org.example.labs.service.DisciplineService;
import org.example.labs.soap.contract.CreateDisciplineRequest;
import org.example.labs.soap.contract.CreateDisciplineResponse;
import org.example.labs.soap.contract.DeleteDisciplineRequest;
import org.example.labs.soap.contract.DeleteDisciplineResponse;
import org.example.labs.soap.contract.DisciplinePortType;
import org.example.labs.soap.contract.GetDisciplineRequest;
import org.example.labs.soap.contract.GetDisciplineResponse;
import org.example.labs.soap.contract.LabsFaultMessage;
import org.example.labs.soap.contract.ListDisciplinesRequest;
import org.example.labs.soap.contract.ListDisciplinesResponse;
import org.example.labs.soap.contract.SearchDisciplinesRequest;
import org.example.labs.soap.contract.SearchDisciplinesResponse;
import org.example.labs.soap.contract.UpdateDisciplineRequest;
import org.example.labs.soap.contract.UpdateDisciplineResponse;

@SchemaValidation(type = SchemaValidation.SchemaValidationType.IN)
@WebService(
        endpointInterface = "org.example.labs.soap.contract.DisciplinePortType",
        targetNamespace = "urn:labs",
        serviceName = "DisciplineSoapService",
        portName = "DisciplinePort",
        wsdlLocation = "classpath:wsdl/disciplines.wsdl"
)
public class DisciplineEndpoint implements DisciplinePortType {

    private final DisciplineService service;
    private static final SoapMapping MAPPER = SoapMapping.INSTANCE;

    private final EndpointSupport support;

    public DisciplineEndpoint(DisciplineService service, Validator validator) {
        this.service = service;
        this.support = new EndpointSupport(validator);
    }

    @Override
    public CreateDisciplineResponse createDiscipline(CreateDisciplineRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new CreateDisciplineResponse();
            var input = support.validated(MAPPER.disciplineRequest(request.getDiscipline()));
            response.setDiscipline(MAPPER.discipline(service.saveDiscipline(input)));
            return response;
        });
    }

    @Override
    public ListDisciplinesResponse listDisciplines(ListDisciplinesRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new ListDisciplinesResponse();
            service.getDisciplines().stream().map(MAPPER::discipline).forEach(response.getDiscipline()::add);
            return response;
        });
    }

    @Override
    public SearchDisciplinesResponse searchDisciplines(SearchDisciplinesRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new SearchDisciplinesResponse();
            var filter = support.validated(MAPPER.disciplineFilter(request.getFilter()));
            response.setPage(MAPPER.disciplinePage(service.search(filter)));
            return response;
        });
    }

    @Override
    public GetDisciplineResponse getDiscipline(GetDisciplineRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new GetDisciplineResponse();
            response.setDiscipline(MAPPER.discipline(service.getDiscipline(request.getId())));
            return response;
        });
    }

    @Override
    public UpdateDisciplineResponse updateDiscipline(UpdateDisciplineRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new UpdateDisciplineResponse();
            var input = support.validated(MAPPER.disciplineRequest(request.getDiscipline()));
            response.setDiscipline(MAPPER.discipline(service.update(request.getId(), input)));
            return response;
        });
    }

    @Override
    public DeleteDisciplineResponse deleteDiscipline(DeleteDisciplineRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new DeleteDisciplineResponse();
            service.delete(request.getId());
            return response;
        });
    }
}
