package org.example.labs.config;

import jakarta.validation.Validator;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.example.labs.endpoints.DisciplineEndpoint;
import org.example.labs.endpoints.LabsEndpoint;
import org.example.labs.service.DisciplineService;
import org.example.labs.service.LabWorkService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class SoapConfig {

    @Bean(destroyMethod = "stop")
    public Endpoint labsEndpoint(Bus bus, LabWorkService service, Validator validator) {
        var endpoint = new EndpointImpl(bus, new LabsEndpoint(service, validator));
        endpoint.publish("/lab-works");
        return endpoint;
    }

    @Bean(destroyMethod = "stop")
    public Endpoint disciplineEndpoint(Bus bus, DisciplineService service, Validator validator) {
        var endpoint = new EndpointImpl(bus, new DisciplineEndpoint(service, validator));
        endpoint.publish("/disciplines");
        return endpoint;
    }
}
