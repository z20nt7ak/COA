package org.example.labs.endpoints;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import org.example.labs.exceptions.InvalidSearchException;

final class SoapDates {

    private SoapDates() {}

    static LocalDate date(XMLGregorianCalendar source) {
        if (source == null) {
            return null;
        }
        try {
            return LocalDate.of(source.getEonAndYear().intValueExact(), source.getMonth(), source.getDay());
        } catch (DateTimeException | ArithmeticException e) {
            throw new InvalidSearchException("Некорректная дата");
        }
    }

    static XMLGregorianCalendar dateTime(ZonedDateTime source) {
        String value = source.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        return DatatypeFactory.newDefaultInstance().newXMLGregorianCalendar(value);
    }
}
