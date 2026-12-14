package uk.gov.hmcts.reform.cwrdapi.config;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.cwrdapi.util.JsonFeignResponseUtil;

/**
 * MVC and Feign use Boot's Jackson 3 {@link JsonMapper}. Feign response decoding uses
 * that same mapper. Do not set {@code spring.http.converters.preferred-json-mapper=jackson2}.
 */
@Configuration
public class JacksonConfiguration {

    @Bean
    public JsonMapperBuilderCustomizer caseWorkerJsonMapperCustomizer() {
        return ApplicationJsonMapper::configure;
    }

    @Bean
    SmartInitializingSingleton bindSharedJsonMapper(JsonMapper jsonMapper) {
        return () -> JsonFeignResponseUtil.useMapper(jsonMapper);
    }
}
