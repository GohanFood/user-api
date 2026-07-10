package com.delivery.user.advice;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ErrorResponse {

    private final ErrorData error;

    public ErrorResponse(String code, String message, String traceId) {
        this.error = new ErrorData(code, message, traceId);
    }

    public ErrorData getError() {
        return error;
    }

    public static class ErrorData {
        private final String code;
        private final String message;
        @JsonProperty("trace_id")
        private final String traceId;

        public ErrorData(String code, String message, String traceId) {
            this.code = code;
            this.message = message;
            this.traceId = traceId;
        }

        public String getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }

        public String getTraceId() {
            return traceId;
        }
    }
}
