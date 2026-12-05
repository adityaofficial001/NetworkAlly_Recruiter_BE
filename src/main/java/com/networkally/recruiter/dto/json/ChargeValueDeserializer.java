package com.networkally.recruiter.dto.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class ChargeValueDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() == null) {
            return null;
        }
        if (parser.currentToken().isNumeric()) {
            return parser.getDecimalValue().stripTrailingZeros().toPlainString();
        }
        String text = parser.getValueAsString();
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim().replace("%", "").trim();
    }
}
