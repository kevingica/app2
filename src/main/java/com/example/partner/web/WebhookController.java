package com.example.partner.web;

import com.example.partner.dto.CreateRunbookRequest;
import com.example.partner.service.KnowledgeClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class WebhookController {

    private final KnowledgeClient kc;

    @Value("${webhook.secret:}")
    private String webhookSecret;

    @PostMapping
    public ResponseEntity<?> handleWebhook(HttpServletRequest request,
                                           @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
                                           @RequestHeader Map<String,String> headers) throws Exception {
        String payload = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);

        // Optional: verify signature when secret is set (GitHub style sha256)
        if (webhookSecret != null && !webhookSecret.isBlank()) {
            if (signature == null || !verifySignature(webhookSecret, payload, signature)) {
                return ResponseEntity.status(401).body(Map.of("error","invalid signature"));
            }
        }

        // Basic handling: create a runbook in Project A to note the webhook event.
        CreateRunbookRequest rb = new CreateRunbookRequest();
        rb.setServiceId(1L); // assume service id 1 exists — you can map repo -> serviceId in real setup
        rb.setTitle("Auto-runbook: webhook event");
        rb.setMarkdown("Auto-created runbook from partner-service webhook. Payload:\n\n```\n" + payload + "\n```");
        rb.setSeverity("LOW");

        var resp = kc.createRunbook(rb);
        return ResponseEntity.ok(Map.of("created", resp));
    }

    private boolean verifySignature(String secret, String payload, String signatureHeader) throws Exception {
        // signatureHeader expected like: sha256=...
        if (signatureHeader == null || !signatureHeader.startsWith("sha256=")) return false;
        String sig = signatureHeader.substring("sha256=".length());
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        String expected = sb.toString();
        return constantTimeEquals(expected, sig);
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int r = 0;
        for (int i = 0; i < a.length(); i++) r |= a.charAt(i) ^ b.charAt(i);
        return r == 0;
    }
}
