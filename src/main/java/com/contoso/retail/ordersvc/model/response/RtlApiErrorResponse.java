package com.contoso.retail.ordersvc.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.util.Map;

@Data @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RtlApiErrorResponse {
    private String correlationId;
    private String errorCode;
    private String errorMessage;
    private Map<String, String> fieldValidationErrors;
    @Builder.Default private Instant errorTimestamp = Instant.now();
}
