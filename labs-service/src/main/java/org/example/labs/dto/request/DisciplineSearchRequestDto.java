package org.example.labs.dto.request;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

import static org.example.labs.validation.Limits.*;

@Getter
@Setter
@XmlAccessorType(XmlAccessType.PROPERTY)
public class DisciplineSearchRequestDto extends PageOptions {
    @NotBlank(message = "Укажите направление сортировки")
    @Pattern(regexp = "(?i)asc|desc", message = "Направление сортировки должно быть asc или desc")
    private String sortDirection = "asc";
    @Size(min = 1, max = IDS_MAX, message = IDS_SIZE_MESSAGE)
    @Getter(onMethod_ = {@XmlElementWrapper(nillable = true), @XmlElement(name = "item", nillable = true)})
    private List<@NotNull(message = "ID не может быть пустым") @Positive(message = "ID должен быть положительным числом") Long> ids;
    private String name;
    @Min(value = PRACTICE_HOURS_MIN, message = PRACTICE_HOURS_MESSAGE)
    @Max(value = PRACTICE_HOURS_MAX, message = PRACTICE_HOURS_MESSAGE)
    private Long practiceHoursFrom, practiceHoursTo;
    @PositiveOrZero(message = LABS_COUNT_MESSAGE)
    private Long labsCountFrom;
    @PositiveOrZero(message = LABS_COUNT_MESSAGE)
    private Long labsCountTo;
}
