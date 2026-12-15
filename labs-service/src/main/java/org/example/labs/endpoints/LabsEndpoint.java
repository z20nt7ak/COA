package org.example.labs.endpoints;

import jakarta.jws.WebService;
import jakarta.validation.Validator;
import org.apache.cxf.annotations.SchemaValidation;
import org.example.labs.service.LabWorkService;
import org.example.labs.soap.contract.CreateLabWorkRequest;
import org.example.labs.soap.contract.CreateLabWorkResponse;
import org.example.labs.soap.contract.DeleteLabWorkRequest;
import org.example.labs.soap.contract.DeleteLabWorkResponse;
import org.example.labs.soap.contract.GetLabWorkByMinIdRequest;
import org.example.labs.soap.contract.GetLabWorkByMinIdResponse;
import org.example.labs.soap.contract.GetLabWorkRequest;
import org.example.labs.soap.contract.GetLabWorkResponse;
import org.example.labs.soap.contract.GetLabWorksByMaxDifficultyRequest;
import org.example.labs.soap.contract.GetLabWorksByMaxDifficultyResponse;
import org.example.labs.soap.contract.GroupLabWorksByNameRequest;
import org.example.labs.soap.contract.GroupLabWorksByNameResponse;
import org.example.labs.soap.contract.LabWorkPortType;
import org.example.labs.soap.contract.LabsFaultMessage;
import org.example.labs.soap.contract.LinkLabWorkRequest;
import org.example.labs.soap.contract.LinkLabWorkResponse;
import org.example.labs.soap.contract.ListLabWorksRequest;
import org.example.labs.soap.contract.ListLabWorksResponse;
import org.example.labs.soap.contract.SearchLabWorksRequest;
import org.example.labs.soap.contract.SearchLabWorksResponse;
import org.example.labs.soap.contract.UnlinkLabWorkRequest;
import org.example.labs.soap.contract.UnlinkLabWorkResponse;
import org.example.labs.soap.contract.UpdateLabWorkRequest;
import org.example.labs.soap.contract.UpdateLabWorkResponse;

@SchemaValidation(type = SchemaValidation.SchemaValidationType.IN)
@WebService(
        endpointInterface = "org.example.labs.soap.contract.LabWorkPortType",
        targetNamespace = "urn:labs",
        serviceName = "LabWorkSoapService",
        portName = "LabWorkPort",
        wsdlLocation = "classpath:wsdl/lab-works.wsdl"
)
public class LabsEndpoint implements LabWorkPortType {

    private final LabWorkService service;
    private static final SoapMapping MAPPER = SoapMapping.INSTANCE;

    private final EndpointSupport support;

    public LabsEndpoint(LabWorkService service, Validator validator) {
        this.service = service;
        this.support = new EndpointSupport(validator);
    }

    @Override
    public CreateLabWorkResponse createLabWork(CreateLabWorkRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new CreateLabWorkResponse();
            var input = support.validated(MAPPER.labWorkRequest(request.getLabWork()));
            response.setLabWork(MAPPER.labWork(service.saveLabWork(input)));
            return response;
        });
    }

    @Override
    public ListLabWorksResponse listLabWorks(ListLabWorksRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new ListLabWorksResponse();
            service.getLabWorks().stream().map(MAPPER::labWork).forEach(response.getLabWork()::add);
            return response;
        });
    }

    @Override
    public SearchLabWorksResponse searchLabWorks(SearchLabWorksRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new SearchLabWorksResponse();
            var filter = support.validated(MAPPER.labWorkFilter(request.getFilter()));
            response.setPage(MAPPER.labWorkPage(service.search(filter)));
            return response;
        });
    }

    @Override
    public GetLabWorkResponse getLabWork(GetLabWorkRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new GetLabWorkResponse();
            response.setLabWork(MAPPER.labWork(service.getLabWork(request.getId())));
            return response;
        });
    }

    @Override
    public UpdateLabWorkResponse updateLabWork(UpdateLabWorkRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new UpdateLabWorkResponse();
            var input = support.validated(MAPPER.labWorkRequest(request.getLabWork()));
            response.setLabWork(MAPPER.labWork(service.update(request.getId(), input)));
            return response;
        });
    }

    @Override
    public DeleteLabWorkResponse deleteLabWork(DeleteLabWorkRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new DeleteLabWorkResponse();
            service.delete(request.getId());
            return response;
        });
    }

    @Override
    public GetLabWorkByMinIdResponse getLabWorkByMinId(GetLabWorkByMinIdRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new GetLabWorkByMinIdResponse();
            response.setLabWork(MAPPER.labWork(service.getByMinId()));
            return response;
        });
    }

    @Override
    public GetLabWorksByMaxDifficultyResponse getLabWorksByMaxDifficulty(GetLabWorksByMaxDifficultyRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new GetLabWorksByMaxDifficultyResponse();
            int page = request.getPage() == null ? 1 : request.getPage();
            int size = request.getSize() == null ? 5 : request.getSize();
            response.setPage(MAPPER.labWorkPage(service.getByMaxDifficulty(page, size)));
            return response;
        });
    }

    @Override
    public GroupLabWorksByNameResponse groupLabWorksByName(GroupLabWorksByNameRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new GroupLabWorksByNameResponse();
            int page = request.getPage() == null ? 1 : request.getPage();
            int size = request.getSize() == null ? 5 : request.getSize();
            response.setPage(MAPPER.nameGroupPage(service.groupByName(page, size)));
            return response;
        });
    }

    @Override
    public LinkLabWorkResponse linkLabWork(LinkLabWorkRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new LinkLabWorkResponse();
            service.changeLink(request.getId(), request.getDisciplineId(), true);
            return response;
        });
    }

    @Override
    public UnlinkLabWorkResponse unlinkLabWork(UnlinkLabWorkRequest request) throws LabsFaultMessage {
        return support.invoke(() -> {
            var response = new UnlinkLabWorkResponse();
            service.changeLink(request.getId(), request.getDisciplineId(), false);
            return response;
        });
    }
}
