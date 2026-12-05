package com.networkally.recruiter.dto.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.math.BigDecimal;

public class MoneyDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() != null && parser.currentToken().isNumeric()) {
            return parser.getDecimalValue().stripTrailingZeros().toPlainString();
        }
        String text = parser.getValueAsString();
        if (text == null || text.isBlank()) {
            return null;
        }
        String digits = text.replaceAll("[^0-9.]", "");
        if (digits.isEmpty() || ".".equals(digits)) {
            return text.trim();
        }
        return new BigDecimal(digits).stripTrailingZeros().toPlainString();
    }
}
