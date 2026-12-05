package com.networkally.recruiter.dto.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class FlexibleIntegerDeserializer extends JsonDeserializer<Integer> {

    @Override
    public Integer deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() == null || parser.currentToken().isStructStart()) {
            return null;
        }
        if (parser.currentToken().isNumeric()) {
            return parser.getDecimalValue().intValue();
        }
        String text = parser.getValueAsString();
        if (text == null || text.isBlank()) {
            return null;
        }
        String digits = text.trim().replaceAll("[^0-9].*$", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("Expected a number but received '" + text.trim() + "'");
        }
        return Integer.valueOf(digits);
    }
}
