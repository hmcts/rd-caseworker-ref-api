package uk.gov.hmcts.reform.cwrdapi.config;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.StaffProfileCreationRequest;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.StaffProfileRoleRequest;
import uk.gov.hmcts.reform.cwrdapi.controllers.response.LrdOrgInfoServiceResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JacksonContractRoundTripTest {

    private final JsonMapper jsonMapper = ApplicationJsonMapper.create();

    @Test
    void staffProfileSnakeCaseRoundTripsAndTrimsRole() {
        String body = """
                {
                  "email_id": "staff@justice.gov.uk",
                  "first_name": "Ann",
                  "last_name": "Bee",
                  "region": "London",
                  "user_type": "CTSC",
                  "services": [],
                  "base_locations": [],
                  "roles": [
                    {
                      "role_id": 1,
                      "role": "  Senior Tribunal Caseworker  ",
                      "is_primary": true
                    }
                  ],
                  "skills": [],
                  "unexpected": "ignored"
                }
                """;

        StaffProfileCreationRequest request = jsonMapper.readValue(body, StaffProfileCreationRequest.class);

        assertThat(request.getEmailId()).isEqualTo("staff@justice.gov.uk");
        assertThat(request.getFirstName()).isEqualTo("Ann");
        assertThat(request.getLastName()).isEqualTo("Bee");
        assertThat(request.getRoles()).hasSize(1);
        StaffProfileRoleRequest role = request.getRoles().get(0);
        assertThat(role.getRole()).isEqualTo("Senior Tribunal Caseworker");
        assertThat(role.isPrimaryFlag()).isTrue();

        JsonNode written = jsonMapper.readTree(jsonMapper.writeValueAsString(request));
        assertThat(written.get("email_id").asString()).isEqualTo("staff@justice.gov.uk");
        assertThat(written.get("first_name").asString()).isEqualTo("Ann");
        assertThat(written.has("unexpected")).isFalse();
    }

    @Test
    void upperCamelCaseDoesNotBindSnakeCaseStaffProfile() {
        String body = """
                {
                  "email_id": "staff@justice.gov.uk",
                  "FirstName": "Ann",
                  "LastName": "Bee"
                }
                """;

        StaffProfileCreationRequest request = jsonMapper.readValue(body, StaffProfileCreationRequest.class);

        assertThat(request.getEmailId()).isEqualTo("staff@justice.gov.uk");
        assertThat(request.getFirstName()).isNull();
        assertThat(request.getLastName()).isNull();
    }

    @Test
    void omittedBooleanDefaultsWhenFailOnNullForPrimitivesDisabled() {
        String body = """
                {
                  "role_id": 2,
                  "role": "Legal Caseworker"
                }
                """;

        StaffProfileRoleRequest role = jsonMapper.readValue(body, StaffProfileRoleRequest.class);

        assertThat(role.getRoleId()).isEqualTo(2);
        assertThat(role.getRole()).isEqualTo("Legal Caseworker");
        assertThat(role.isPrimaryFlag()).isFalse();
    }

    @Test
    void lrdOrgInfoServiceResponseUsesSnakeCase() {
        String body = """
                {
                  "service_id": 6,
                  "org_unit": "HMCTS",
                  "service_code": "AAA6",
                  "ccd_case_types": ["MoneyClaimCase"]
                }
                """;

        LrdOrgInfoServiceResponse response = jsonMapper.readValue(body, LrdOrgInfoServiceResponse.class);

        assertThat(response.getServiceId()).isEqualTo(6L);
        assertThat(response.getOrgUnit()).isEqualTo("HMCTS");
        assertThat(response.getServiceCode()).isEqualTo("AAA6");
        assertThat(response.getCcdCaseTypes()).isEqualTo(List.of("MoneyClaimCase"));
    }
}
