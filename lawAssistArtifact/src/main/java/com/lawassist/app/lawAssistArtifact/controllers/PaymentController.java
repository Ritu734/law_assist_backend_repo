package com.lawassist.app.lawAssistArtifact.controllers;

import com.lawassist.app.lawAssistArtifact.aiService.UserService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final String KEY_ID = "rzp_test_YOUR_KEY_ID";
    private final String KEY_SECRET = "YOUR_SECRET_KEY";

    @Autowired
    private UserService userService;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> data) throws RazorpayException {
        RazorpayClient client = new RazorpayClient(KEY_ID, KEY_SECRET);

        JSONObject orderRequest = new JSONObject();
        // Amount comes from Flutter in INR, Razorpay needs it in Paise
        orderRequest.put("amount", (Integer) data.get("amount") * 100);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "txn_law_" + System.currentTimeMillis());

        Order order = client.orders.create(orderRequest);
        return ResponseEntity.ok(order.toString());
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> data) {
        String orderId = data.get("order_id");
        String paymentId = data.get("payment_id");
        String signature = data.get("signature");
        String userEmail = data.get("email");

        try {
            // This utility method performs the HMAC-SHA256 check internally
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", orderId);
            options.put("razorpay_payment_id", paymentId);
            options.put("razorpay_signature", signature);

            boolean isValid = Utils.verifyPaymentSignature(options, KEY_SECRET);

            if (isValid) {
                userService.upgradeToPremium(userEmail);
                return ResponseEntity.ok(Map.of("status", "success"));
            } else {
                return ResponseEntity.status(400).body(Map.of("status", "invalid_signature"));
            }
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}
