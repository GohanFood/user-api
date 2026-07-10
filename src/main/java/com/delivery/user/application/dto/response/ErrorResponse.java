package com.delivery.user.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ErrorResponse(
        ErrorData error
) {
    public record ErrorData(
            String code,
            String message,
            @JsonProperty("trace_id") String traceId,
            Object details
    ) {
    }
}
