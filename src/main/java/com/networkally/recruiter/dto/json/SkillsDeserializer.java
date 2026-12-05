package com.networkally.recruiter.dto.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SkillsDeserializer extends JsonDeserializer<List<String>> {

    @Override
    public List<String> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() == JsonToken.VALUE_STRING || parser.currentToken() == JsonToken.VALUE_NUMBER_INT) {
            return split(parser.getValueAsString());
        }
        if (parser.currentToken() != JsonToken.START_ARRAY) {
            return new ArrayList<>();
        }
        List<String> skills = new ArrayList<>();
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            if (parser.currentToken() == JsonToken.VALUE_STRING || parser.currentToken().isNumeric()) {
                skills.addAll(split(parser.getValueAsString()));
            }
        }
        return skills;
    }

    static List<String> split(String raw) {
        List<String> skills = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return skills;
        }
        for (String part : raw.split(",")) {
            String skill = part.trim();
            if (!skill.isEmpty()) {
                skills.add(skill);
            }
        }
        return skills;
    }
}
