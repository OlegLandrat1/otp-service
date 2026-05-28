package com.otp.model;

public class OtpConfig {
    private int otpTtlSeconds;
    private int otpLength;

    public OtpConfig(int otpTtlSeconds, int otpLength) {
        this.otpTtlSeconds = otpTtlSeconds;
        this.otpLength = otpLength;
    }

    public int getOtpTtlSeconds() { return otpTtlSeconds; }
    public void setOtpTtlSeconds(int otpTtlSeconds) { this.otpTtlSeconds = otpTtlSeconds; }
    public int getOtpLength() { return otpLength; }
    public void setOtpLength(int otpLength) { this.otpLength = otpLength; }
}
