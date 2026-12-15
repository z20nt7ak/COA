package org.example.labs.endpoints;

import jakarta.xml.bind.JAXBElement;
import java.util.List;
import org.example.labs.dto.request.DisciplineRequestDto;
import org.example.labs.dto.request.DisciplineSearchRequestDto;
import org.example.labs.dto.request.LabWorkRequestDto;
import org.example.labs.dto.request.LabWorkSearchRequestDto;
import org.example.labs.dto.request.PageOptions.SortCriterion;
import org.example.labs.dto.response.DisciplineResponseDto;
import org.example.labs.dto.response.LabWorkResponseDto;
import org.example.labs.dto.response.NameGroupResponseDto;
import org.example.labs.dto.response.PageResponseDto;
import org.example.labs.enums.Difficulty;
import org.example.labs.soap.contract.Discipline;
import org.example.labs.soap.contract.DisciplineData;
import org.example.labs.soap.contract.DisciplineFilter;
import org.example.labs.soap.contract.DisciplinePage;
import org.example.labs.soap.contract.LabWork;
import org.example.labs.soap.contract.LabWorkData;
import org.example.labs.soap.contract.LabWorkFilter;
import org.example.labs.soap.contract.LabWorkPage;
import org.example.labs.soap.contract.NameGroup;
import org.example.labs.soap.contract.NameGroupPage;
import org.example.labs.soap.contract.ObjectFactory;
import org.example.labs.soap.contract.SoapDifficulty;
import org.example.labs.soap.contract.SoapSortCriterion;
import org.example.labs.soap.contract.SortCriteria;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {SoapDates.class, SoapValues.class}, unmappedTargetPolicy = ReportingPolicy.ERROR)
interface SoapMapping {

    SoapMapping INSTANCE = Mappers.getMapper(SoapMapping.class);
    ObjectFactory SOAP = new ObjectFactory();

    LabWorkRequestDto labWorkRequest(LabWorkData source);

    DisciplineRequestDto disciplineRequest(DisciplineData source);

    @BeanMapping(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    LabWorkSearchRequestDto labWorkFilter(LabWorkFilter source);

    @BeanMapping(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    DisciplineSearchRequestDto disciplineFilter(DisciplineFilter source);

    LabWork labWork(LabWorkResponseDto source);

    Discipline discipline(DisciplineResponseDto source);

    LabWorkPage labWorkPage(PageResponseDto<LabWorkResponseDto> source);

    DisciplinePage disciplinePage(PageResponseDto<DisciplineResponseDto> source);

    NameGroupPage nameGroupPage(PageResponseDto<NameGroupResponseDto> source);

    NameGroup nameGroup(NameGroupResponseDto source);

    SortCriterion sortCriterion(SoapSortCriterion source);

    Difficulty difficulty(SoapDifficulty source);

    default JAXBElement<Discipline> wrapDiscipline(DisciplineResponseDto source) {
        return SOAP.createLabWorkDiscipline(discipline(source));
    }

    default List<SortCriterion> sort(SortCriteria source) {
        return source == null ? null : source.getCriterion().stream().map(this::sortCriterion).toList();
    }
}
