package com.zosh.service;

import com.zosh.service.gateway.RazorpayService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class RazorpayWebhookTest {

    @Test
    @DisplayName("Valid webhook signature should pass verification")
    void testValidWebhookSignature() {
        RazorpayService razorpayService = new RazorpayService();
        String webhookSecret = "test_webhook_secret_123456789";
        ReflectionTestUtils.setField(razorpayService, "razorpayWebhookSecret", webhookSecret);

        String payload = "{\"event\":\"payment_link.completed\",\"payload\":{\"payment_link\":{\"id\":\"plink_123\"},\"payment\":{\"id\":\"pay_123\",\"amount\":50000,\"currency\":\"INR\"}}}";
        
        // Compute expected signature
        String expectedSignature = computeTestHmac(payload, webhookSecret);
        
        boolean isValid = razorpayService.verifyWebhookSignature(payload, expectedSignature);
        
        assertTrue(isValid, "Valid signature should pass verification");
    }

    @Test
    @DisplayName("Tampered webhook payload should fail verification")
    void testTamperedWebhookPayload() {
        RazorpayService razorpayService = new RazorpayService();
        String webhookSecret = "test_webhook_secret_123456789";
        ReflectionTestUtils.setField(razorpayService, "razorpayWebhookSecret", webhookSecret);

        String originalPayload = "{\"event\":\"payment_link.completed\",\"payload\":{\"payment_link\":{\"id\":\"plink_123\"},\"payment\":{\"id\":\"pay_123\",\"amount\":50000}}}";
        String tamperedPayload = "{\"event\":\"payment_link.completed\",\"payload\":{\"payment_link\":{\"id\":\"plink_123\"},\"payment\":{\"id\":\"pay_123\",\"amount\":100000}}}";
        
        // Compute signature with original payload
        String originalSignature = computeTestHmac(originalPayload, webhookSecret);
        
        // Try to verify with tampered payload
        boolean isValid = razorpayService.verifyWebhookSignature(tamperedPayload, originalSignature);
        
        assertFalse(isValid, "Tampered payload should fail verification");
    }

    @Test
    @DisplayName("Wrong signature should fail verification")
    void testWrongWebhookSignature() {
        RazorpayService razorpayService = new RazorpayService();
        String webhookSecret = "test_webhook_secret_123456789";
        ReflectionTestUtils.setField(razorpayService, "razorpayWebhookSecret", webhookSecret);

        String payload = "{\"event\":\"payment_link.completed\"}";
        String wrongSignature = "wrong_signature_12345";
        
        boolean isValid = razorpayService.verifyWebhookSignature(payload, wrongSignature);
        
        assertFalse(isValid, "Wrong signature should fail verification");
    }

    @Test
    @DisplayName("Missing webhook secret should fail verification")
    void testMissingWebhookSecret() {
        RazorpayService razorpayService = new RazorpayService();
        // Don't set webhook secret - leave it empty/null
        ReflectionTestUtils.setField(razorpayService, "razorpayWebhookSecret", "");

        String payload = "{\"event\":\"payment_link.completed\"}";
        String signature = "any_signature";
        
        boolean isValid = razorpayService.verifyWebhookSignature(payload, signature);
        
        assertFalse(isValid, "Missing webhook secret should fail verification");
    }

    /**
     * Helper method to compute HMAC SHA256 for testing
     */
    private String computeTestHmac(String data, String secret) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec secretKey = new javax.crypto.spec.SecretKeySpec(
                secret.getBytes(), 0, secret.getBytes().length, "HmacSHA256");
            mac.init(secretKey);
            
            byte[] rawHmac = mac.doFinal(data.getBytes());
            
            StringBuilder sb = new StringBuilder();
            for (byte b : rawHmac) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
