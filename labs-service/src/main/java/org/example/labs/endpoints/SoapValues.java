package org.example.labs.endpoints;

import jakarta.xml.bind.JAXBElement;
import java.util.List;
import org.example.labs.dto.request.ExistingDisciplineDto;
import org.example.labs.enums.Difficulty;
import org.example.labs.soap.contract.DisciplineReference;
import org.example.labs.soap.contract.IdList;
import org.example.labs.soap.contract.ObjectFactory;
import org.example.labs.soap.contract.SoapDifficulty;

final class SoapValues {

    private static final ObjectFactory SOAP = new ObjectFactory();

    private SoapValues() {}

    static Difficulty unwrapDifficulty(JAXBElement<SoapDifficulty> source) {
        var difficulty = source == null ? null : source.getValue();
        return difficulty == null ? null : Difficulty.valueOf(difficulty.name());
    }

    static ExistingDisciplineDto unwrapDiscipline(JAXBElement<DisciplineReference> source) {
        var reference = source == null ? null : source.getValue();
        return reference == null ? null : new ExistingDisciplineDto(reference.getId());
    }

    static JAXBElement<SoapDifficulty> wrapDifficulty(Difficulty source) {
        return SOAP.createLabWorkDifficulty(source == null ? null : SoapDifficulty.valueOf(source.name()));
    }

    static List<Long> ids(IdList source) {
        return source == null ? null : source.getId();
    }
}
