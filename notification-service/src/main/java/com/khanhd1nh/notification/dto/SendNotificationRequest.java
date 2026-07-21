package com.khanhd1nh.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class SendNotificationRequest {

    @NotNull(message = "User ID is required")
    private UUID userId;

    private UUID orderId;

    private String channel = "EMAIL";

    @NotBlank(message = "Template is required")
    private String template;

    public SendNotificationRequest() {
    }

    public SendNotificationRequest(UUID userId, UUID orderId, String template) {
        this.userId = userId;
        this.orderId = orderId;
        this.template = template;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }
}
