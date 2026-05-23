package com.roomify.dto;


import lombok.Data;

@Data
public class PaymentRequestDto {

    private Long bookingId;   
    private Long userId;       
    private Double amount;      
    private String currency;    
    private String paymentMethod; 
}