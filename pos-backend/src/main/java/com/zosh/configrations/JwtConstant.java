package com.zosh.configrations;

public class JwtConstant {
    private static String secretKey;
    public static final String JWT_HEADER = "Authorization";
    private static final int MIN_SECRET_LENGTH = 32; // 256 bits

    public static synchronized String getSecretKey() {
        if (secretKey == null || secretKey.isBlank()) {
            String envSecret = System.getenv("JWT_SECRET");
            if (envSecret == null || envSecret.isBlank()) {
                throw new IllegalStateException(
                    "JWT_SECRET environment variable is not set. " +
                    "Please set JWT_SECRET with a secure key of at least " + MIN_SECRET_LENGTH + " bytes."
                );
            }
            if (envSecret.length() < MIN_SECRET_LENGTH) {
                throw new IllegalStateException(
                    "JWT_SECRET must be at least " + MIN_SECRET_LENGTH + " bytes long. " +
                    "Provided secret is only " + envSecret.length() + " bytes."
                );
            }
            secretKey = envSecret;
        }
        return secretKey;
    }

    public static synchronized void setSecretKey(String key) {
        if (key != null && !key.isBlank()) {
            if (key.length() < MIN_SECRET_LENGTH) {
                throw new IllegalStateException(
                    "JWT_SECRET must be at least " + MIN_SECRET_LENGTH + " bytes long. " +
                    "Provided secret is only " + key.length() + " bytes."
                );
            }
            secretKey = key;
        }
    }
}
