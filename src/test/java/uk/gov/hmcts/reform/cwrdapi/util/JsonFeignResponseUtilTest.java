package uk.gov.hmcts.reform.cwrdapi.util;

import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import uk.gov.hmcts.reform.cwrdapi.controllers.advice.StaffReferenceException;
import uk.gov.hmcts.reform.cwrdapi.controllers.response.LrdOrgInfoServiceResponse;
import uk.gov.hmcts.reform.cwrdapi.controllers.response.UserProfileCreationResponse;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class JsonFeignResponseUtilTest {

    @Test
    void testDecode() {
        Map<String, Collection<String>> header = new HashMap<>();
        Collection<String> list = new ArrayList<>();
        header.put("content-encoding", list);

        Response response = Response.builder().status(200).reason("OK").headers(header)
                .body("{\"userIdentifier\": 1}", UTF_8).request(mock(Request.class)).build();
        Optional<Object> createUserProfileResponseOptional = JsonFeignResponseUtil.decode(response,
                UserProfileCreationResponse.class);

        assertThat(createUserProfileResponseOptional).isNotEmpty();
    }

    @Test
    void testDecode_returnsEmpty_whenBodyIsNull() {
        Map<String, Collection<String>> header = new HashMap<>();
        Response response = Response.builder().status(200).reason("OK").headers(header)
                .request(mock(Request.class)).build();

        Optional<Object> decoded = JsonFeignResponseUtil.decode(response, UserProfileCreationResponse.class);

        assertThat(decoded).isEmpty();
    }

    @Test
    void testMapObjectToList_returnsEmpty_whenBodyIsNull() {
        Map<String, Collection<String>> header = new HashMap<>();
        Response response = Response.builder().status(200).reason("OK").headers(header)
                .request(mock(Request.class)).build();

        List<Object> mapped = JsonFeignResponseUtil.mapObjectToList(response, LrdOrgInfoServiceResponse.class);

        assertThat(mapped).isEmpty();
    }

    @Test
    void test_Decode_fails_with_ioException() {
        Map<String, Collection<String>> header = new HashMap<>();
        Collection<String> list = new ArrayList<>();
        header.put("content-encoding", list);

        Response.Body bodyMock = mock(Response.Body.class);
        Response response = Response.builder().status(200).reason("OK").headers(header).body(bodyMock)
                .request(mock(Request.class)).build();

 

        Optional<Object> createUserProfileResponseOptional = JsonFeignResponseUtil.decode(response,
                UserProfileCreationResponse.class);
        assertThat(createUserProfileResponseOptional).isEmpty();
    }

    @Test
    void test_convertHeaders() {
        Map<String, Collection<String>> header = new HashMap<>();
        Collection<String> list = new ArrayList<>(Arrays.asList("gzip", "request-context", "x-powered-by",
                "content-length"));
        header.put("content-encoding", list);

        HttpHeaders responseHeader = JsonFeignResponseUtil.convertHeaders(header);
        assertThat(responseHeader.isEmpty()).isFalse();

        Collection<String> emptylist = new ArrayList<>();
        header.put("content-encoding", emptylist);
        HttpHeaders responseHeader1 = JsonFeignResponseUtil.convertHeaders(header);

        assertThat(responseHeader1.get("content-encoding")).isEmpty();
    }

    @Test
    void test_toResponseEntity_with_payload_not_empty() {
        Map<String, Collection<String>> header = new HashMap<>();
        Collection<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        header.put("content-encoding", list);

        Response response = Response.builder().status(200).reason("OK").headers(header)
                .body("{\"idamId\": 1}", UTF_8).request(mock(Request.class)).build();
        ResponseEntity entity = JsonFeignResponseUtil.toResponseEntity(response, UserProfileCreationResponse.class);
        assertThat(entity).isNotNull();
        assertThat(entity.getStatusCode().value()).isEqualTo(200);
        assertThat(entity.getHeaders().isEmpty()).isFalse();
        assertThat(((UserProfileCreationResponse) entity.getBody()).getIdamId()).isEqualTo("1");
    }

    @Test
    void test_privateConstructor() throws Exception {
        Constructor<JsonFeignResponseUtil> constructor = JsonFeignResponseUtil.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        constructor.newInstance((Object[]) null);
    }

    @Test
    @SuppressWarnings("unchecked")
    void test_mapObjectToList() {
        Map<String, Collection<String>> header = new HashMap<>();
        Collection<String> list = new ArrayList<>();
        header.put("content-encoding", list);
        String responseBody = "[\n"
                + "  {\n"
                + "    \"jurisdiction\": \"Civil\",\n"
                + "    \"service_id\": 6,\n"
                + "    \"org_unit\": \"HMCTS\",\n"
                + "    \"business_area\": \"Civil, Family and Tribunals\",\n"
                + "    \"sub_business_area\": \"Civil and Family\",\n"
                + "    \"service_description\": \"Specified Money Claims\",\n"
                + "    \"service_code\": \"AAA6\",\n"
                + "    \"service_short_description\": \"Specified Money Claims\",\n"
                + "    \"ccd_service_name\": \"CMC\",\n"
                + "    \"last_update\": \"2020-11-02T16:28:37.259752\",\n"
                + "    \"ccd_case_types\": [\n"
                + "      \"MoneyClaimCase\",\n"
                + "      \"CMC_ExceptionRecord\"\n"
                + "    ]\n"
                + "  }\n"
                + "]";

        Response response = Response.builder().status(200).reason("OK").headers(header)
                .body(responseBody, UTF_8).request(mock(Request.class)).build();
        ResponseEntity<Object> responseEntity =
                JsonFeignResponseUtil.toResponseEntityWithListBody(
                response,
                LrdOrgInfoServiceResponse.class);
        List<LrdOrgInfoServiceResponse> listLrdServiceMapping =
                (List<LrdOrgInfoServiceResponse>)responseEntity.getBody();
        assertFalse(listLrdServiceMapping.isEmpty());
    }

    @Test
    void test_mapObjectToEmptyList() {
        Map<String, Collection<String>> header = new HashMap<>();
        Collection<String> list = new ArrayList<>();
        header.put("content-encoding", list);
        String responseBody = "";
        Response response = Response.builder().status(200).reason("OK").headers(header)
                .body(responseBody, UTF_8).request(mock(Request.class)).build();
        Assertions.assertThrows(StaffReferenceException.class, () ->
            JsonFeignResponseUtil.toResponseEntityWithListBody(
                    response,LrdOrgInfoServiceResponse.class));
    }
}