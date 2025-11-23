package com.fre;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/v1")
public class TransactionController {
    private final RabbitTemplate rabbitTemplate;
    public static final String QUEUE_NAME = "transaction_queue";

    public TransactionController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Operation(summary = "Submit a transaction for fraud check",
            description = "Accepts a Transaction payload and enqueues it for asynchronous rule evaluation.",
            responses = {
                    @ApiResponse(responseCode = "202", description = "Accepted",
                            content = @Content(schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "503", description = "Service Unavailable when broker unreachable")
            })
    @PostMapping("/check")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> checkTransaction(@RequestBody Transaction transaction) {
        String checkId = "chk_" + UUID.randomUUID();
        try {
            Map<String, Object> message = Map.of(
                    "checkId", checkId,
                    "transaction", transaction
            );

            rabbitTemplate.convertAndSend(QUEUE_NAME, message);

            return Map.of(
                    "checkId", checkId,
                    "status", "PENDING",
                    "links", Map.of("result", "/v1/results/" + checkId)
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Failed to enqueue transaction for fraud check. Please try again later.",
                    e
            );
        }
    }
}
