package uk.gov.hmcts.reform.cwrdapi.config;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Slf4j
public class TrimStringFields extends ValueDeserializer<Object> {
    @Override
    public Object deserialize(JsonParser jp, DeserializationContext dc) {
        try {
            JsonNode node = jp.readValueAsTree();
            if (nonNull(node) && node.isString() && isNotEmpty(node.asString())) {
                return node.asString().trim();
            }
        } catch (JacksonException e) {
            log.error("Exception while trimming request fields");
        }
        return null;
    }
}
