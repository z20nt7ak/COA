package org.example.labs.soap;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import org.example.labs.dto.request.PageOptions.SortCriterion;

public class SortCriterionAdapter extends XmlAdapter<SortCriterionAdapter.Criterion, SortCriterion> {
    public static class Criterion {
        public String field;
        public String direction;
    }

    @Override
    public SortCriterion unmarshal(Criterion value) {
        return new SortCriterion(value.field, value.direction);
    }

    @Override
    public Criterion marshal(SortCriterion value) {
        Criterion result = new Criterion();
        result.field = value.field();
        result.direction = value.direction();
        return result;
    }
}
