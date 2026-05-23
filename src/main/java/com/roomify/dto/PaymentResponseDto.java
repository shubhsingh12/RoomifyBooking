package com.roomify.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponseDto {

    private Long bookingId;
    private String status; 
    private String transactionId;
    private Double amount;
    private String message; 
    private LocalDateTime paymentTime;
}