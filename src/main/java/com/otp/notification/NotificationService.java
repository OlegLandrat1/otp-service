package com.otp.notification;

public interface NotificationService {
    void sendCode(String destination, String code);
}
