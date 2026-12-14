package uk.gov.hmcts.reform.cwrdapi.config;

import com.launchdarkly.sdk.server.LDClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.UrlHandlerFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import uk.gov.hmcts.reform.cwrdapi.util.AuditInterceptor;
import uk.gov.hmcts.reform.cwrdapi.util.FeatureConditionEvaluation;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {


    @Bean
    public LDClient ldClient(@Value("${launchdarkly.sdk.key}") String sdkKey) {
        return new LDClient(sdkKey);
    }

    @Autowired
    private FeatureConditionEvaluation featureConditionEvaluation;

    @Autowired
    AuditInterceptor auditInterceptor;

    /**
     * Spring Framework 7 removed {@code PathMatchConfigurer#setUseTrailingSlashMatch}.
     * Wrap trailing-slash requests so mappings continue to match Boot 3 behaviour.
     */
    @Bean
    public FilterRegistrationBean<UrlHandlerFilter> trailingSlashUrlHandlerFilter() {
        UrlHandlerFilter filter = UrlHandlerFilter
                .trailingSlashHandler("/**")
                .wrapRequest()
                .build();
        FilterRegistrationBean<UrlHandlerFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        //Launch Darkly Feature Toggle
        registry.addInterceptor(featureConditionEvaluation)
                .addPathPatterns("/refdata/case-worker",
                        "/refdata/case-worker/idam-roles-mapping",
                        "/refdata/case-worker/users",
                        "/refdata/case-worker/users/sync",
                        "/refdata/case-worker/upload-file",
                        "/refdata/internal/staff/usersByServiceName",
                        "/refdata/case-worker/skill",
                        "/refdata/case-worker/user-type",
                        "/refdata/case-worker/job-title",
                        "/refdata/case-worker/profile",
                        "/refdata/case-worker/job-title",
                        "/refdata/case-worker/profile/search-by-name",
                        "/refdata/case-worker/profile/search",
                        "/refdata/case-worker/profile/search-by-id");


        //Audit Interceptor
        registry.addInterceptor(auditInterceptor)
            .addPathPatterns("/refdata/case-worker/upload-file");
    }
}
