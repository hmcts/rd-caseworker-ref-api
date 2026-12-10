package uk.gov.hmcts.reform.cwrdapi.controllers.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonDeserialize;
import uk.gov.hmcts.reform.cwrdapi.config.TrimStringFields;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(builderMethodName = "caseWorkersLocationRequest")
public class CaseWorkerLocationRequest {

    @JsonProperty("location_id")
    private Integer locationId;
    @JsonProperty("location")
    @JsonDeserialize(using = TrimStringFields.class)
    private String location;
    @JsonProperty("is_primary")
    private boolean isPrimaryFlag;
}
