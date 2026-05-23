package com.roomify.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roomify.dto.BookingResponseDto;
import com.roomify.dto.RoomBookingDto;
import com.roomify.response.ResponseApi;
import com.roomify.service.BookingService;
import com.roomify.service.PaymentService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequiredArgsConstructor
@RequestMapping("/booking")
public class BookingController {

	private final BookingService bookingService;
	private final PaymentService paymentService;
	
	@PostMapping("/bookMyRoom")
	public ResponseApi<BookingResponseDto> postMethodName(@RequestBody RoomBookingDto bookingDto,HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
		String token=null;
		if (authHeader != null && authHeader.startsWith("Bearer ")) {

              token = authHeader.substring(7);
		 }
		return  bookingService.bookMyRoom(bookingDto,token) ;
	}
	@GetMapping("/getBookingDetails/{id}")
	public BookingResponseDto getBookingDetails(@PathVariable Long id) {
		
		return bookingService.getBookingDetails(id);
	}
	
	@GetMapping("/getMyBooking/{id}")
	public List<BookingResponseDto> getMyBooking(@PathVariable Long	 id) {
		return bookingService.getMyBooking(id);
	}
	
	@GetMapping("/makePayment/{bookingId}")
	public ResponseApi<BookingResponseDto> makePayment(@PathVariable Long bookingId, HttpServletRequest request) {
		  String authHeader = request.getHeader("Authorization");
		    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
		        throw new RuntimeException("Invalid token");
		    }

		    String token = authHeader.substring(7);
		return paymentService.makePayment(bookingId,token);
	}
	
	@GetMapping("/cancleBooking/{bookingId}")
	public void cancleBooking(@PathVariable Long bookingId) {
		bookingService.cancleBooking(bookingId);
	}
	
	@GetMapping("/checkAvailability")
	public Boolean checkAvailability(@RequestParam Long roomId,LocalDate checkIn,LocalDate checkOut) {
		return bookingService.checkAvailability(roomId,checkIn,checkOut);
	}
	
	
    @GetMapping("/occupied-room-ids")
    public ResponseEntity<Set<Long>> getOccupiedRooms() {
        return ResponseEntity.ok(bookingService.getOccupiedRoomIds());
    }

  
    @GetMapping("/checkout-map")
    public ResponseEntity<Map<Long, Long>> getCheckoutMap() {
        return ResponseEntity.ok(bookingService.getCheckoutMap());
    }
	@GetMapping("/checkOutMyBooking/{bookingId}")
	public ResponseApi<?> getMethodName(@PathVariable Long bookingId) {
		return bookingService.checkOutMyBooking(bookingId);
	}
	@GetMapping("/getTotalBooking")
	public Integer getTotalBooking(HttpServletRequest request) {
		return bookingService.getTotalBooking(request);
	}
	
	
}
