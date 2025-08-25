package com.swiftlogic.esb.Models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IntegrationMessage<T> {

    private String messageId;
    private String correlationId;
    private String messageType;
    private String source;
    private String destination;
    private Instant timestamp;
    private T payload;
    private String errorMessage;
    private Map<String, Object> headers;
    private Integer retryCount;
    private String version;

    @Builder.Default
    private MessagePriority priority = MessagePriority.NORMAL;

    public enum MessagePriority {
        LOW(1),
        NORMAL(5),
        HIGH(10),
        CRITICAL(15);

        private final int value;

        MessagePriority(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    /**
     * Add or update a header
     */
    public void setHeader(String key, Object value) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        headers.put(key, value);
    }

    /**
     * Get a header value
     */
    public Object getHeader(String key) {
        return headers != null ? headers.get(key) : null;
    }

    /**
     * Get a header value with type casting
     */
    @SuppressWarnings("unchecked")
    public <H> H getHeader(String key, Class<H> type) {
        Object value = getHeader(key);
        if (value != null && type.isAssignableFrom(value.getClass())) {
            return (H) value;
        }
        return null;
    }

    /**
     * Check if message has errors
     */
    public boolean hasError() {
        return errorMessage != null && !errorMessage.isEmpty();
    }

    /**
     * Increment retry count
     */
    public void incrementRetryCount() {
        if (retryCount == null) {
            retryCount = 1;
        } else {
            retryCount++;
        }
    }

    /**
     * Check if message has exceeded max retry attempts
     */
    public boolean hasExceededMaxRetries(int maxRetries) {
        return retryCount != null && retryCount >= maxRetries;
    }

    /**
     * Create a copy of this message with new payload
     */
    public <U> IntegrationMessage<U> withNewPayload(U newPayload) {
        return IntegrationMessage.<U>builder()
                .messageId(this.messageId)
                .correlationId(this.correlationId)
                .messageType(this.messageType)
                .source(this.source)
                .destination(this.destination)
                .timestamp(this.timestamp)
                .payload(newPayload)
                .errorMessage(this.errorMessage)
                .headers(this.headers != null ? new HashMap<>(this.headers) : null)
                .retryCount(this.retryCount)
                .version(this.version)
                .priority(this.priority)
                .build();
    }

    /**
     * Create an error response message
     */
    public IntegrationMessage<T> createErrorResponse(String error) {
        return IntegrationMessage.<T>builder()
                .messageId(UUID.randomUUID().toString())
                .correlationId(this.correlationId)
                .messageType("ERROR_RESPONSE")
                .source("ESB")
                .destination(this.source)
                .timestamp(Instant.now())
                .payload(this.payload)
                .errorMessage(error)
                .headers(this.headers != null ? new HashMap<>(this.headers) : null)
                .version(this.version)
                .priority(this.priority)
                .build();
    }

    /**
     * Create a success response message
     */
    public IntegrationMessage<T> createSuccessResponse() {
        return IntegrationMessage.<T>builder()
                .messageId(UUID.randomUUID().toString())
                .correlationId(this.correlationId)
                .messageType("SUCCESS_RESPONSE")
                .source("ESB")
                .destination(this.source)
                .timestamp(Instant.now())
                .payload(this.payload)
                .headers(this.headers != null ? new HashMap<>(this.headers) : null)
                .version(this.version)
                .priority(this.priority)
                .build();
    }

    @Override
    public String toString() {
        return String.format("IntegrationMessage{messageId='%s', correlationId='%s', messageType='%s', source='%s', destination='%s', hasError=%b}",
                messageId, correlationId, messageType, source, destination, hasError());
    }
}