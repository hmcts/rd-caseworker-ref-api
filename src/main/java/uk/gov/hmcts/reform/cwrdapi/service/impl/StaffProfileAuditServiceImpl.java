package uk.gov.hmcts.reform.cwrdapi.service.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.cwrdapi.config.ApplicationJsonMapper;
import uk.gov.hmcts.reform.cwrdapi.controllers.request.StaffProfileCreationRequest;
import uk.gov.hmcts.reform.cwrdapi.domain.StaffAudit;
import uk.gov.hmcts.reform.cwrdapi.oidc.JwtGrantedAuthoritiesConverter;
import uk.gov.hmcts.reform.cwrdapi.repository.StaffAuditRepository;
import uk.gov.hmcts.reform.cwrdapi.service.IStaffProfileAuditService;
import uk.gov.hmcts.reform.cwrdapi.util.AuditStatus;
import uk.gov.hmcts.reform.idam.client.models.UserInfo;

import java.time.LocalDateTime;

import static java.util.Objects.nonNull;

@Component
@Slf4j
public class StaffProfileAuditServiceImpl implements IStaffProfileAuditService {

    @Value("${loggingComponentName}")
    private String loggingComponentName;

    @Autowired
    @Lazy
    private JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter;

    @Autowired
    private StaffAuditRepository staffAuditRepository;

    // Non-final so unit tests can inject a failing mapper for JacksonException coverage.
    private static JsonMapper objectMapper = ApplicationJsonMapper.configure(
                    JsonMapper.builder().findAndAddModules())
            .changeDefaultPropertyInclusion(incl ->
                    incl.withValueInclusion(JsonInclude.Include.NON_NULL))
            .build();


    @Async
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void saveStaffAudit(AuditStatus auditStatus, String errorMessage, String caseWorkerId,
                               StaffProfileCreationRequest staffProfileCreationRequest, String operationType) {
        try {

            if (errorMessage != null && errorMessage.length() > 512) {
                errorMessage = errorMessage.substring(0, 511);
            }

            UserInfo userInfo = jwtGrantedAuthoritiesConverter.getUserInfo();
            String userId = (nonNull(userInfo) && nonNull(userInfo.getUid())) ? userInfo.getUid() : null;
            String request = objectMapper.writeValueAsString(staffProfileCreationRequest);

            StaffAudit staffAudit = StaffAudit.builder()
                    .status(auditStatus.getStatus().toUpperCase())
                    .requestTimeStamp(LocalDateTime.now())
                    .errorDescription(errorMessage)
                    .authenticatedUserId(userId)
                    .caseWorkerId(caseWorkerId)
                    .operationType(operationType)
                    .requestLog(request)
                    .build();

            staffAuditRepository.save(staffAudit);
        } catch (JacksonException e) {
            log.error("{}:: Failure error Message {} in saveStaffAudit {}  ", loggingComponentName, e.getMessage(),
                    caseWorkerId);
        }
    }
}
