package org.example.labs.soap;

import jakarta.xml.bind.annotation.XmlType;
import java.util.List;
import java.util.function.Function;
import org.example.labs.dto.response.DisciplineResponseDto;
import org.example.labs.dto.response.LabWorkResponseDto;
import org.example.labs.dto.response.NameGroupResponseDto;
import org.example.labs.dto.response.PageResponseDto;
import org.example.labs.enums.Difficulty;

public final class LabsSoapTypes {
    private LabsSoapTypes() {}

    public static class Coordinates {
        public int x;
        public Double y;
    }

    public static class Discipline {
        public Long id;
        public String name;
        public long practiceHours;
        public Long labsCount;

        static Discipline from(DisciplineResponseDto source) {
            if (source == null) {
                return null;
            }
            Discipline result = new Discipline();
            result.id = source.id();
            result.name = source.name();
            result.practiceHours = source.practiceHours();
            result.labsCount = source.labsCount();
            return result;
        }
    }

    public static class LabWork {
        public Long id;
        public String name;
        public Coordinates coordinates;
        public String creationDate;
        public Integer minimalPoint;
        public Difficulty difficulty;
        public Discipline discipline;

        static LabWork from(LabWorkResponseDto source) {
            LabWork result = new LabWork();
            result.id = source.id();
            result.name = source.name();
            result.coordinates = new Coordinates();
            result.coordinates.x = source.coordinates().x();
            result.coordinates.y = source.coordinates().y();
            result.creationDate = source.creationDate().toOffsetDateTime().toString();
            result.minimalPoint = source.minimalPoint();
            result.difficulty = source.difficulty();
            result.discipline = Discipline.from(source.discipline());
            return result;
        }
    }

    public static class NameGroup {
        public String name;
        public long count;

        static NameGroup from(NameGroupResponseDto source) {
            NameGroup result = new NameGroup();
            result.name = source.name();
            result.count = source.count();
            return result;
        }
    }

    @XmlType(name = "PageMetadata")
    public static class PageMetadata {
        public int page;
        public int size;
        public long totalElements;
        public int totalPages;

        <T, R> List<R> copyFrom(PageResponseDto<T> source, Function<T, R> map) {
            page = source.page();
            size = source.size();
            totalElements = source.totalElements();
            totalPages = source.totalPages();
            return source.content().stream().map(map).toList();
        }
    }

    public static class LabWorkPage extends PageMetadata {
        public List<LabWork> content;

        static LabWorkPage from(PageResponseDto<LabWorkResponseDto> source) {
            LabWorkPage result = new LabWorkPage();
            result.content = result.copyFrom(source, LabWork::from);
            return result;
        }
    }

    public static class DisciplinePage extends PageMetadata {
        public List<Discipline> content;

        static DisciplinePage from(PageResponseDto<DisciplineResponseDto> source) {
            DisciplinePage result = new DisciplinePage();
            result.content = result.copyFrom(source, Discipline::from);
            return result;
        }
    }

    public static class NameGroupPage extends PageMetadata {
        public List<NameGroup> content;

        static NameGroupPage from(PageResponseDto<NameGroupResponseDto> source) {
            NameGroupPage result = new NameGroupPage();
            result.content = result.copyFrom(source, NameGroup::from);
            return result;
        }
    }
}
