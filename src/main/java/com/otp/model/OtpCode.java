package com.otp.model;

import java.time.LocalDateTime;

public class OtpCode {
    private int id;
    private String operationId;
    private String status;
    private LocalDateTime createdAt;

    public OtpCode(int id, String operationId, String status, LocalDateTime createdAt) {
        this.id = id;
        this.operationId = operationId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public OtpCode(String operationId, String status) {
        this.operationId = operationId;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getOperationId() { return operationId; }
    public void setOperationId(String operationId) { this.operationId = operationId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
