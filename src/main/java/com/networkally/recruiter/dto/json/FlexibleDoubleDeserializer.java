package com.networkally.recruiter.dto.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class FlexibleDoubleDeserializer extends JsonDeserializer<Double> {

    @Override
    public Double deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() == null) {
            return null;
        }
        if (parser.currentToken().isNumeric()) {
            return parser.getDoubleValue();
        }
        String text = parser.getValueAsString();
        if (text == null || text.isBlank()) {
            return null;
        }
        String number = text.trim().replaceAll("[^0-9.].*$", "");
        if (number.isEmpty() || ".".equals(number)) {
            throw new IllegalArgumentException("Experience must be a number of years");
        }
        try {
            return Double.valueOf(number);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Experience must be a number of years");
        }
    }
}
