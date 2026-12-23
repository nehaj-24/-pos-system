package com.zosh.controller;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.zosh.domain.PaymentGateway;
import com.zosh.exception.UserException;
import com.zosh.modal.PaymentOrder;
import com.zosh.modal.User;
import com.zosh.payload.response.PaymentLinkResponse;
import com.zosh.service.PaymentService;
import com.zosh.service.UserService;
import com.zosh.service.gateway.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;
    private final RazorpayService razorpayService;


//    @PostMapping("/create")
//    public ResponseEntity<PaymentLinkResponse> createPaymentLink(
//            @RequestHeader("Authorization") String jwt,
//            @RequestParam Long planId,
//            @RequestParam PaymentGateway paymentMethod) throws UserException, RazorpayException, StripeException {
//
//
//            User user = userService.getUserFromJwtToken(jwt);
//
//
//
//            PaymentLinkResponse paymentLinkResponse =
//                    paymentService.initiatePayment(user, planId, paymentMethod);
//            return ResponseEntity.ok(paymentLinkResponse);
//
//
//    }



//    @PatchMapping("/proceed")
//    public ResponseEntity<Boolean> proceedPayment(
//            @RequestParam String paymentId,
//            @RequestParam String paymentLinkId) throws Exception {
//
//            PaymentOrder paymentOrder = paymentService.
//                    getPaymentOrderByPaymentId(paymentLinkId);
//            Boolean success = paymentService.ProceedPaymentOrder(
//                    paymentOrder,
//                    paymentId, paymentLinkId);
//            return ResponseEntity.ok(success);
//
//    }

    /**
     * Razorpay webhook endpoint for payment notifications
     * Public endpoint (permitAll in SecurityConfig) - no authentication required
     * Verifies X-Razorpay-Signature against raw request body
     */
    @PostMapping("/razorpay-webhook")
    public ResponseEntity<?> handleRazorpayWebhook(
            @RequestBody String rawBody,
            @RequestHeader("X-Razorpay-Signature") String signature) {
        
        try {
            // Verify webhook signature
            if (!razorpayService.verifyWebhookSignature(rawBody, signature)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid webhook signature");
            }

            // Process the webhook
            paymentService.processRazorpayWebhook(rawBody);

            return ResponseEntity.ok("Webhook processed successfully");
        } catch (Exception e) {
            // Log but don't expose internal errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Webhook processing failed");
        }
    }
}

