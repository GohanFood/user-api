package com.delivery.user.advice;

import com.delivery.user.application.exception.CpfAlreadyExistsException;
import com.delivery.user.application.exception.EmailAlreadyExistsException;
import com.delivery.user.application.exception.InvalidCredentialsException;
import com.delivery.user.domain.user.exception.InvalidCpfException;
import com.delivery.user.domain.user.exception.UserNotFoundException;
import com.delivery.user.domain.user.exception.WeakPasswordException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String TRACE_ID_KEY = "traceId";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String traceId = generateTraceId();
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Erro de validação");
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_INPUT", message, traceId);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", ex.getMessage(), traceId);
    }

    @ExceptionHandler(CpfAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleCpfAlreadyExists(CpfAlreadyExistsException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.CONFLICT, "CPF_ALREADY_EXISTS", ex.getMessage(), traceId);
    }

    @ExceptionHandler(InvalidCpfException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCpf(InvalidCpfException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, "INVALID_CPF", ex.getMessage(), traceId);
    }

    @ExceptionHandler(WeakPasswordException.class)
    public ResponseEntity<ErrorResponse> handleWeakPassword(WeakPasswordException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, "WEAK_PASSWORD", ex.getMessage(), traceId);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", ex.getMessage(), traceId);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", ex.getMessage(), traceId);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.FORBIDDEN, "FORBIDDEN", "Acesso negado", traceId);
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(
            org.springframework.security.core.AuthenticationException ex) {
        String traceId = generateTraceId();
        return buildResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Token ausente ou inválido", traceId);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        String traceId = generateTraceId();
        log.error("Erro não tratado [traceId={}]", traceId, ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "Erro interno do servidor", traceId);
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status, String code, String message, String traceId) {
        ErrorResponse body = new ErrorResponse(code, message, traceId);
        return ResponseEntity.status(status).body(body);
    }

    private String generateTraceId() {
        String traceId = UUID.randomUUID().toString();
        MDC.put(TRACE_ID_KEY, traceId);
        return traceId;
    }
}
