package com.roomify.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   
    
    @JoinColumn(name = "room_id", nullable = false)
    private Long roomId;
    private Long userId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int guests;
    private Double totalPrice;
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    private String paymentStatus;   
    private String bookingReference;  
    private LocalDateTime createdAt; 
}