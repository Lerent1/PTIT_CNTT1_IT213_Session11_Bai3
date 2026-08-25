package com.rikkei.ss11.b3.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/bank")
public class BankTransferController {

    private static final Logger log = LoggerFactory.getLogger(BankTransferController.class);

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> processTransfer(@RequestBody Map<String, Object> requestPayload) {
        log.info("Processing bank transfer request: {}", requestPayload);
        log.info("Executing account verification and fraud detection scan...");

        String currentTraceId = MDC.get("traceId");
        log.info("Bank transfer completed successfully for traceId={}", currentTraceId);

        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Giao dịch thành công",
                "traceId", currentTraceId != null ? currentTraceId : "N/A"
        ));
    }
}
