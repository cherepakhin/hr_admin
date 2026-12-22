package ru.perm.v.hradmin.controller;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToDirectionConverter implements Converter<String, Direction> {

    @Override
    public Direction convert(String source) {
        if (source == null || source.isBlank()) {
            return Direction.ASC;
        }
        try {
            return Direction.valueOf(source.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid direction: " + source + ". Must be 'asc' or 'desc'.");
        }
    }
}
