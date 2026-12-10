package uk.gov.hmcts.reform.cwrdapi.util;

import feign.Response;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.cwrdapi.config.ApplicationJsonMapper;
import uk.gov.hmcts.reform.cwrdapi.controllers.advice.StaffReferenceException;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static uk.gov.hmcts.reform.cwrdapi.util.CaseWorkerConstants.ERROR_IN_PARSING_THE_FEIGN_RESPONSE;

@SuppressWarnings("unchecked")
public class JsonFeignResponseUtil {
    private static JsonMapper json = ApplicationJsonMapper.create();

    public static void useMapper(JsonMapper jsonMapper) {
        json = jsonMapper;
    }

    private JsonFeignResponseUtil() {

    }

    public static Optional<Object> decode(Response response, Object clazz) {
        Optional<Object> result = Optional.empty();
        if (response.body() != null) {
            try {
                result = Optional.ofNullable(json.readValue(response.body().asReader(Charset.defaultCharset()),
                        (Class<Object>) clazz));
            } catch (IOException | RuntimeException e) {
                // Jackson 3 raises unchecked JacksonException; mocked empty readers may raise IAE.
                result = Optional.empty();
            }
        }
        return result;
    }

    public static List<Object> mapObjectToList(Response response, Object clazz) {
        List<Object> result = List.of();
        if (response.body() != null) {
            try {
                JavaType type = json.getTypeFactory().constructCollectionType(List.class, (Class<?>) clazz);
                result = json.readValue(response.body().asReader(Charset.defaultCharset()), type);
            } catch (IOException | RuntimeException e) {
                throw new StaffReferenceException(INTERNAL_SERVER_ERROR,
                        String.format(ERROR_IN_PARSING_THE_FEIGN_RESPONSE, ((Class<?>) clazz).getSimpleName()),
                        e.getLocalizedMessage());
            }
        }
        return result;
    }

    public static ResponseEntity<Object> toResponseEntity(Response response, Object clazz) {
        Optional<Object>  payload = decode(response, clazz);

        return ResponseEntity.status(HttpStatus.valueOf(response.status()))
                .headers(convertHeaders(response.headers()))
                .body(payload.orElse("unknown"));
    }

    public static ResponseEntity<Object> toResponseEntityWithListBody(Response response, Object clazz) {
        List<Object> payload = mapObjectToList(response, clazz);

        return ResponseEntity.status(HttpStatus.valueOf(response.status()))
                .headers(convertHeaders(response.headers()))
                .body(payload);
    }

    public static HttpHeaders convertHeaders(Map<String, Collection<String>> responseHeaders) {
        HttpHeaders responseEntityHeaders = new HttpHeaders();
        responseHeaders.forEach((key, value) -> {
            if (!(key.equalsIgnoreCase("request-context") || key
                    .equalsIgnoreCase("x-powered-by") || key
                    .equalsIgnoreCase("content-length"))) {
                responseEntityHeaders.put(key, new ArrayList<>(value));
            }
        });
        return responseEntityHeaders;
    }
}
