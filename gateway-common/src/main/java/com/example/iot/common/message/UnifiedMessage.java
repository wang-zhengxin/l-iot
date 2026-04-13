package com.example.iot.common.message;

import java.time.Instant;
import java.util.Map;

public record UnifiedMessage(
    String messageId,
    String traceId,
    String productKey,
    String deviceId,
    String protocolType,
    MessageType messageType,
    Instant timestamp,
    Map<String, Object> payload,
    Map<String, Object> extFields,
    String direction,
    String sessionId
) {
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String messageId;
        private String traceId;
        private String productKey;
        private String deviceId;
        private String protocolType;
        private MessageType messageType;
        private Instant timestamp;
        private Map<String, Object> payload;
        private Map<String, Object> extFields;
        private String direction;
        private String sessionId;

        public Builder messageId(String messageId) {
            this.messageId = messageId;
            return this;
        }

        public Builder traceId(String traceId) {
            this.traceId = traceId;
            return this;
        }

        public Builder productKey(String productKey) {
            this.productKey = productKey;
            return this;
        }

        public Builder deviceId(String deviceId) {
            this.deviceId = deviceId;
            return this;
        }

        public Builder protocolType(String protocolType) {
            this.protocolType = protocolType;
            return this;
        }

        public Builder messageType(MessageType messageType) {
            this.messageType = messageType;
            return this;
        }

        public Builder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder payload(Map<String, Object> payload) {
            this.payload = payload;
            return this;
        }

        public Builder extFields(Map<String, Object> extFields) {
            this.extFields = extFields;
            return this;
        }

        public Builder direction(String direction) {
            this.direction = direction;
            return this;
        }

        public Builder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }

        public UnifiedMessage build() {
            return new UnifiedMessage(
                messageId,
                traceId,
                productKey,
                deviceId,
                protocolType,
                messageType,
                timestamp,
                payload,
                extFields,
                direction,
                sessionId
            );
        }
    }
}
