package uk.gov.hmcts.reform.cwrdapi.service.impl;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Value;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.cwrdapi.config.ApplicationJsonMapper;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.CaseWorkerLocationRequest;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.CaseWorkerServicesRequest;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.SkillsRequest;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.StaffProfileCreationRequest;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.StaffProfileRoleRequest;
import uk.gov.hmcts.reform.cwrdapi.domain.StaffAudit;
import uk.gov.hmcts.reform.cwrdapi.oidc.JwtGrantedAuthoritiesConverter;
import uk.gov.hmcts.reform.cwrdapi.repository.StaffAuditRepository;
import uk.gov.hmcts.reform.cwrdapi.util.AuditStatus;
import uk.gov.hmcts.reform.idam.client.models.UserInfo;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static java.util.Collections.singletonList;
import static java.util.Objects.nonNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static uk.gov.hmcts.reform.cwrdapi.util.CaseWorkerConstants.STAFF_PROFILE_UPDATE;

class StaffProfileAuditServiceImplTest {

    @Value("${loggingComponentName}")
    private String loggingComponentName;

    @Mock
    private JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter;

    @Mock
    private StaffAuditRepository staffAuditRepository;

    private static JsonMapper objectMapper = ApplicationJsonMapper.create();

    @InjectMocks
    StaffProfileAuditServiceImpl staffProfileAuditServiceImpl;

    private JsonMapper originalObjectMapper;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        originalObjectMapper = getStaticObjectMapper();
    }

    @AfterEach
    void tearDown() throws Exception {
        setStaticObjectMapper(originalObjectMapper);
    }

    @Test
    @SuppressWarnings("unchecked")
    void test_SaveStaffAudit() {
        StaffProfileCreationRequest staffProfileCreationRequest = getStaffProfileUpdateRequest();
        UserInfo userInfo = UserInfo.builder()
                            .uid("12345")
                        .build();

        when(jwtGrantedAuthoritiesConverter.getUserInfo()).thenReturn(userInfo);

        String userId = (nonNull(userInfo) && nonNull(userInfo.getUid())) ? userInfo.getUid() : null;
        String request = objectMapper.writeValueAsString(staffProfileCreationRequest);

        String testErrorDescription = "nHint: Number of columns processed may "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "nHint: Number of columns processed may "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "have exceeded limit of   index   columns. Use settings.setMaxColumns(int) "
                + "to define the maximum number of columns your input can have";

        testErrorDescription = testErrorDescription.substring(0, 511);

        StaffAudit staffAudit = StaffAudit.builder()
                .status(AuditStatus.FAILURE.getStatus().toUpperCase())
                .requestTimeStamp(LocalDateTime.now())
                .errorDescription(testErrorDescription)
                .authenticatedUserId(userId)
                .caseWorkerId("1234")
                .operationType(STAFF_PROFILE_UPDATE)
                .requestLog(request)
                .build();

        when(staffAuditRepository.save(any())).thenReturn(staffAudit);


        staffProfileAuditServiceImpl.saveStaffAudit(AuditStatus.FAILURE, testErrorDescription,
                "1234", staffProfileCreationRequest, STAFF_PROFILE_UPDATE);

        verify(staffAuditRepository, times(1))
                .save(any());

        assertThat(staffAudit.getErrorDescription().length()).isEqualTo(511);

    }

    @Test
    void test_SaveStaffAudit_swallowsJacksonException() throws Exception {
        UserInfo userInfo = UserInfo.builder().uid("12345").build();
        when(jwtGrantedAuthoritiesConverter.getUserInfo()).thenReturn(userInfo);

        JsonMapper failingMapper = mock(JsonMapper.class);
        when(failingMapper.writeValueAsString(any())).thenThrow(mock(JacksonException.class));
        setStaticObjectMapper(failingMapper);

        final StaffProfileCreationRequest staffProfileCreationRequest = getStaffProfileUpdateRequest();
        Assertions.assertThatCode(() ->
                staffProfileAuditServiceImpl.saveStaffAudit(AuditStatus.FAILURE, "error",
                        "1234", staffProfileCreationRequest, STAFF_PROFILE_UPDATE))
                .doesNotThrowAnyException();

        verify(staffAuditRepository, never()).save(any());
    }

    @Test
    void test_SaveStaffAudit_for_error_message_less_than_512() {
        StaffProfileCreationRequest staffProfileCreationRequest = getStaffProfileUpdateRequest();
        UserInfo userInfo = UserInfo.builder()
                .uid("12345")
                .build();

        when(jwtGrantedAuthoritiesConverter.getUserInfo()).thenReturn(userInfo);

        String userId = (nonNull(userInfo) && nonNull(userInfo.getUid())) ? userInfo.getUid() : null;
        String request = objectMapper.writeValueAsString(staffProfileCreationRequest);

        String testErrorDescription = "Error message length is less than 512 ";

        StaffAudit staffAudit = StaffAudit.builder()
                .status(AuditStatus.FAILURE.getStatus().toUpperCase())
                .requestTimeStamp(LocalDateTime.now())
                .errorDescription(testErrorDescription)
                .authenticatedUserId(userId)
                .caseWorkerId("1234")
                .operationType(STAFF_PROFILE_UPDATE)
                .requestLog(request)
                .build();

        when(staffAuditRepository.save(any())).thenReturn(staffAudit);


        staffProfileAuditServiceImpl.saveStaffAudit(AuditStatus.FAILURE, testErrorDescription,
                "1234", staffProfileCreationRequest, STAFF_PROFILE_UPDATE);

        verify(staffAuditRepository, times(1))
                .save(any());

    }

    @Test
    void test_SaveStaffAudit_for_error_message_is_null_2() {

        StaffProfileCreationRequest staffProfileCreationRequest = getStaffProfileUpdateRequest();
        UserInfo userInfo = UserInfo.builder()
                .uid("12345")
                .build();

        when(jwtGrantedAuthoritiesConverter.getUserInfo()).thenReturn(userInfo);

        String userId = (nonNull(userInfo) && nonNull(userInfo.getUid())) ? userInfo.getUid() : null;
        String request = objectMapper.writeValueAsString(staffProfileCreationRequest);

        String testErrorDescription = null;

        StaffAudit staffAudit = StaffAudit.builder()
                .status(AuditStatus.FAILURE.getStatus().toUpperCase())
                .requestTimeStamp(LocalDateTime.now())
                .errorDescription(testErrorDescription)
                .authenticatedUserId(userId)
                .caseWorkerId("1234")
                .operationType(STAFF_PROFILE_UPDATE)
                .requestLog(request)
                .build();

        Assertions.assertThatCode(() ->
                    staffProfileAuditServiceImpl
                            .saveStaffAudit(AuditStatus.FAILURE, testErrorDescription,
                                    "1234",staffProfileCreationRequest, STAFF_PROFILE_UPDATE)
                )
                .doesNotThrowAnyException();

        when(staffAuditRepository.save(any())).thenReturn(staffAudit);


        staffProfileAuditServiceImpl.saveStaffAudit(AuditStatus.FAILURE, testErrorDescription,
                "1234", staffProfileCreationRequest, STAFF_PROFILE_UPDATE);

        verify(staffAuditRepository, times(2))
                .save(any());
    }

    @Test
    void test_SaveStaffAudit_for_error_message_is_null() {

        StaffProfileCreationRequest staffProfileCreationRequest = getStaffProfileUpdateRequest();
        String testErrorDescription = null;

        Assertions.assertThatCode(() ->
                        staffProfileAuditServiceImpl
                                .saveStaffAudit(AuditStatus.FAILURE, testErrorDescription,
                                        "1234",staffProfileCreationRequest, STAFF_PROFILE_UPDATE)
                )
                .doesNotThrowAnyException();
    }

    @Test
    void test_SaveStaffAudit_for_error_message_is_null2() {

        StaffProfileCreationRequest staffProfileCreationRequest = getStaffProfileUpdateRequest();
        UserInfo userInfo = null;

        Assertions.assertThatCode(() -> userInfo.getUid()

                )
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("\"userInfo\" is null");
    }

    @Test
    @SuppressWarnings("unchecked")
    void test_SaveStaffAudit_with_empty_userInfo_userid_null() {

        UserInfo userInfo = UserInfo.builder().uid(null).build();

        Assertions.assertThatCode(() -> userInfo.getUid()).doesNotThrowAnyException();
    }

    @Test
    @SuppressWarnings("unchecked")
    void test_SaveStaffAudit_with_empty_userInfo() {
        StaffProfileCreationRequest staffProfileCreationRequest = getStaffProfileUpdateRequest();
        UserInfo userInfo = null;

        when(jwtGrantedAuthoritiesConverter.getUserInfo()).thenReturn(userInfo);

        String userId = (nonNull(userInfo) && nonNull(userInfo.getUid())) ? userInfo.getUid() : null;
        String request = objectMapper.writeValueAsString(staffProfileCreationRequest);

        String testErrorDescription = "Invalid data";

        StaffAudit staffAudit = StaffAudit.builder()
                .status(AuditStatus.FAILURE.getStatus().toUpperCase())
                .requestTimeStamp(LocalDateTime.now())
                .errorDescription(testErrorDescription)
                .authenticatedUserId(userId)
                .caseWorkerId("1234")
                .operationType(STAFF_PROFILE_UPDATE)
                .requestLog(request)
                .build();

        when(staffAuditRepository.save(any())).thenReturn(staffAudit);


        staffProfileAuditServiceImpl.saveStaffAudit(AuditStatus.FAILURE, testErrorDescription,
                "1234", staffProfileCreationRequest, STAFF_PROFILE_UPDATE);

        verify(staffAuditRepository, times(1))
                .save(any());

    }




    private static JsonMapper getStaticObjectMapper() throws Exception {
        Field field = StaffProfileAuditServiceImpl.class.getDeclaredField("objectMapper");
        field.setAccessible(true);
        return (JsonMapper) field.get(null);
    }

    private static void setStaticObjectMapper(JsonMapper mapper) throws Exception {
        Field field = StaffProfileAuditServiceImpl.class.getDeclaredField("objectMapper");
        field.setAccessible(true);
        field.set(null, mapper);
    }

    private StaffProfileCreationRequest getStaffProfileUpdateRequest() {

        Set<String> idamRoles = new HashSet<>();
        idamRoles.add("IdamRole1");
        idamRoles.add("IdamRole2");

        StaffProfileRoleRequest staffProfileRoleRequest =
                new StaffProfileRoleRequest(1, "testRole1", true);

        CaseWorkerLocationRequest caseWorkerLocationRequest = CaseWorkerLocationRequest
                .caseWorkersLocationRequest()
                .isPrimaryFlag(true)
                .location("testLocation")
                .locationId(1)
                .build();

        CaseWorkerServicesRequest caseWorkerServicesRequest = CaseWorkerServicesRequest
                .caseWorkerServicesRequest()
                .serviceCode("ABCA4")
                .service("service")
                .build();

        SkillsRequest skillsRequest = SkillsRequest
                .skillsRequest()
                .skillId(1)
                .description("training")
                .build();


        StaffProfileCreationRequest staffProfileCreationRequest = StaffProfileCreationRequest
                .staffProfileCreationRequest()
                .suspended(false)
                .caseAllocator(false)
                .taskSupervisor(true)
                .staffAdmin(true)
                .emailId("cwr-func-test-user@test.com")
                .firstName("testFN")
                .lastName("testLN")
                .regionId(1)
                .region("testRegion")
                .userType("testUser1")
                .services(singletonList(caseWorkerServicesRequest))
                .baseLocations(singletonList(caseWorkerLocationRequest))
                .roles(singletonList(staffProfileRoleRequest))
                .skills(singletonList(skillsRequest))
                .build();

        return staffProfileCreationRequest;

    }
}
