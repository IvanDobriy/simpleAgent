package com.example.userapi.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

@Converter
public class SqliteTimestampConverter implements AttributeConverter<Instant, String> {
    private static final DateTimeFormatter READER = new DateTimeFormatterBuilder()
            .appendPattern("uuuu-MM-dd HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .toFormatter()
            .withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter WRITER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSSSSS").withZone(ZoneOffset.UTC);

    @Override
    public String convertToDatabaseColumn(Instant value) {
        return value == null ? null : WRITER.format(value);
    }

    @Override
    public Instant convertToEntityAttribute(String value) {
        return value == null ? null : READER.parse(value, Instant::from);
    }
}
