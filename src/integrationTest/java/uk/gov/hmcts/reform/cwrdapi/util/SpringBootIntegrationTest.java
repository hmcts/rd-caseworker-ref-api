package uk.gov.hmcts.reform.cwrdapi.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.cwrdapi.CaseWorkerRefApiApplication;
import uk.gov.hmcts.reform.cwrdapi.config.ApplicationJsonMapper;
import uk.gov.hmcts.reform.cwrdapi.config.TestApplicationServer;
import uk.gov.hmcts.reform.cwrdapi.wiremock.WireMockContextInitializer;

@ExtendWith({SpringExtension.class})
@SpringBootTest(classes = CaseWorkerRefApiApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ContextConfiguration(initializers = WireMockContextInitializer.class)
public abstract class SpringBootIntegrationTest {

    @Autowired
    protected TestApplicationServer testApplicationServer;

    public static JsonMapper getObjectMapper() {
        return ApplicationJsonMapper.create();
    }

}
