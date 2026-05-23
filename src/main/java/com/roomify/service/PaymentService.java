package com.roomify.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.roomify.dto.BookingResponseDto;
import com.roomify.dto.PaymentRequestDto;
import com.roomify.dto.PaymentResponseDto;
import com.roomify.entity.BookingEntity;
import com.roomify.entity.BookingStatus;
import com.roomify.repository.BookingRepository;
import com.roomify.response.ResponseApi;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {
	private final BookingRepository bookingRepository;
		RestTemplate restTemplate=new RestTemplate();
		String URL="http://localhost:2004/payment";
	
		public ResponseApi<BookingResponseDto> makePayment(Long bookingId,String token) {

		  

		    BookingEntity bookingEntity = bookingRepository.findById(bookingId)
		            .orElseThrow(() -> new RuntimeException("No Booking Found!"));

		    PaymentResponseDto payment = callPaymentService(bookingId, token,bookingEntity);

		    if (payment == null) {
		        throw new RuntimeException("Payment failed");
		    }

		    if ("SUCCESS".equals(payment.getStatus())) {
		        bookingEntity.setStatus(BookingStatus.CONFIRMED);
		        bookingEntity.setPaymentStatus("SUCCESS");
		    } else {
		        bookingEntity.setStatus(BookingStatus.CANCELLED);
		        bookingEntity.setPaymentStatus("FAILED");
		    }

		    bookingRepository.save(bookingEntity);
		    

		    BookingResponseDto response = BookingResponseDto.builder()
		            .bookingId(bookingEntity.getId())
		            .roomId(bookingEntity.getRoomId())
		            .checkInDate(bookingEntity.getCheckInDate())
		            .checkOutDate(bookingEntity.getCheckOutDate())
		            .guests(bookingEntity.getGuests())
		            .totalPrice(bookingEntity.getTotalPrice())
		            .status(bookingEntity.getStatus().name())
		            .paymentStatus(bookingEntity.getPaymentStatus())
		            .bookingReference(bookingEntity.getBookingReference())
		            .createdAt(bookingEntity.getCreatedAt())
		            .build();

		    return ResponseApi.<BookingResponseDto>builder()
		            .success(true)
		            .message("Payment completed")
		            .data(response)
		            .build();
		}
	
	public PaymentResponseDto callPaymentService(Long bookingId, String token,BookingEntity bookingEntity) {

		String API="/makePayment";

	    PaymentRequestDto req = new PaymentRequestDto();
	    req.setBookingId(bookingId);
	    req.setUserId(bookingEntity.getUserId());
	    req.setAmount(bookingEntity.getTotalPrice());
	    req.setCurrency("INR");
	    req.setPaymentMethod("UPI");

	    HttpHeaders headers = new HttpHeaders();
	    headers.set("Authorization", "Bearer " + token);

	    HttpEntity<PaymentRequestDto> entity = new HttpEntity<>(req, headers);

	    ResponseEntity<ResponseApi<PaymentResponseDto>> response =
	            restTemplate.exchange(
	                    URL+API,
	                    HttpMethod.POST,
	                    entity,
	                    new ParameterizedTypeReference<ResponseApi<PaymentResponseDto>>() {}
	            );

	    return response.getBody().getData();
	}

}
