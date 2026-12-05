package com.networkally.recruiter.dto.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.math.BigDecimal;

public class ChargeValueSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator generator, SerializerProvider serializers) throws IOException {
        if (value == null || value.isBlank()) {
            generator.writeNull();
            return;
        }
        try {
            generator.writeNumber(new BigDecimal(value.trim()));
        } catch (NumberFormatException ex) {
            generator.writeString(value);
        }
    }
}
