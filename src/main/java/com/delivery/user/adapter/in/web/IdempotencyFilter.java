package com.delivery.user.adapter.in.web;

import com.delivery.user.adapter.out.persistence.entity.IdempotencyKeyEntity;
import com.delivery.user.adapter.out.persistence.jpa.IdempotencyKeyJpaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public class IdempotencyFilter extends OncePerRequestFilter {

    private static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";

    private final IdempotencyKeyJpaRepository repository;
    private final ObjectMapper objectMapper;

    public IdempotencyFilter(IdempotencyKeyJpaRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String method = request.getMethod();
        String key = request.getHeader(IDEMPOTENCY_KEY_HEADER);

        boolean requiresIdempotency = HttpMethod.POST.matches(method)
                && request.getRequestURI().equals("/api/v1/users");

        if (!requiresIdempotency || key == null || key.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!isValidUUID(key)) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(
                    "{\"error\":{\"code\":\"INVALID_IDEMPOTENCY_KEY\"," +
                            "\"message\":\"Idempotency-Key deve ser um UUID válido\"," +
                            "\"trace_id\":\"" + UUID.randomUUID() + "\"}}");
            return;
        }

        Optional<IdempotencyKeyEntity> existing = repository.findByKey(key);
        if (existing.isPresent()) {
            IdempotencyKeyEntity entity = existing.get();
            response.setStatus(entity.getResponseCode());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(entity.getResponseBody());
            return;
        }

        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(request, responseWrapper);

        int status = responseWrapper.getStatus();
        if (status < 500) {
            String body = new String(responseWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
            saveIdempotencyKey(key, status, body);
        }

        responseWrapper.copyBodyToResponse();
    }

    private void saveIdempotencyKey(String key, int status, String body) {
        try {
            IdempotencyKeyEntity entity = new IdempotencyKeyEntity();
            entity.setKey(key);
            entity.setResponseCode(status);
            entity.setResponseBody(body);
            entity.setCreatedAt(LocalDateTime.now());
            repository.save(entity);
        } catch (Exception e) {
            // Falha ao salvar chave de idempotência não deve quebrar a resposta
        }
    }

    private boolean isValidUUID(String key) {
        try {
            UUID.fromString(key);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
