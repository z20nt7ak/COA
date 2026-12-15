package org.example.labs.dto.request;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.PROPERTY)
public class ExistingDisciplineDto {
    @NotNull(message = "Укажите ID дисциплины")
    @Positive(message = "ID дисциплины должен быть положительным числом")
    private Long id;
}
