package com.roomify.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.roomify.config.JwtFilter;
import com.roomify.config.JwtUtil;
import com.roomify.dto.BookingResponseDto;
import com.roomify.dto.RoomBookingDto;
import com.roomify.dto.RoomDto;
import com.roomify.entity.BookingEntity;
import com.roomify.entity.BookingStatus;
import com.roomify.exceptionHandler.RoomNotAvailableException;
import com.roomify.repository.BookingRepository;
import com.roomify.response.ResponseApi;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {
	
	private final JwtUtil jwtUtil;
	private final BookingRepository bookingRepository;
	RestTemplate restTemplate=new RestTemplate();
	String URL="http://localhost:2002/room";
	
	public ResponseApi<BookingResponseDto> bookMyRoom(RoomBookingDto bookingDto,String token) {
		
		RoomDto roomDto=getRoomFromHotelService(bookingDto.getRoomId(), token);
		if(roomDto==null) {
			throw new RuntimeException("Room Not Found!");
		}
		
		long count = bookingRepository.countOverlappingBookings(
				bookingDto.getRoomId(),
				bookingDto.getCheckIn(),
				bookingDto.getCheckOut()
				);
		
		if(count>0) {
			throw new RoomNotAvailableException("Room not available for selected dates");		}
		
		long days=ChronoUnit.DAYS.between(bookingDto.getCheckIn(), bookingDto.getCheckOut());
		double totalPrice=roomDto.getPrice()*days;
		
		BookingEntity booking=BookingEntity.builder()
					.roomId(bookingDto.getRoomId())
					.userId(jwtUtil.extractId(token))
					.checkInDate(bookingDto.getCheckIn())
					.checkOutDate(bookingDto.getCheckOut())
					.guests(bookingDto.getGuests())
					.totalPrice(totalPrice)
					.status(BookingStatus.PENDING)
					.paymentStatus("PENDING")
					.bookingReference(UUID.randomUUID().toString())
					.createdAt(LocalDateTime.now())
					.build();
	    BookingEntity saved=	bookingRepository.save(booking);
		return ResponseApi.<BookingResponseDto>builder()
				.success(true)
				.message("Your Room Booking Successfully Completed!")
				.timestamp(LocalDateTime.now())
				.data(BookingResponseDto.builder()
						.bookingId(saved.getId())
						.roomId(saved.getRoomId())
						.checkInDate(saved.getCheckInDate())
						.checkOutDate(saved.getCheckOutDate())
						.guests(saved.getGuests())
						.totalPrice(saved.getTotalPrice())
						.status(saved.getStatus().name())
						.paymentStatus(saved.getPaymentStatus())
						.bookingReference(saved.getBookingReference())
						.createdAt(saved.getCreatedAt())
						.build()
						)
				.build();
	}
	
	public RoomDto getRoomFromHotelService(long id,String token) {
		String API="/getRoomById/"+id;
		
		HttpHeaders headers=new HttpHeaders();
		headers.set("Authorization","Bearer "+ token);
		HttpEntity<?> httpEntity=new HttpEntity<>(headers);
		ResponseEntity<RoomDto> responseEntity=restTemplate.exchange(URL+API, HttpMethod.GET,httpEntity,RoomDto.class);
		return responseEntity.getBody();
	}

	public BookingResponseDto getBookingDetails(Long id) {
		
		BookingEntity bookingEntity=bookingRepository.findById(id).orElseThrow(()-> new RuntimeException("No Booking Found!"));
		
		return BookingResponseDto.builder()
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
				
	}

	public List<BookingResponseDto> getMyBooking(Long id) {
		List<BookingEntity> bookingEntity=bookingRepository.findAllByUserId(id);
		return bookingEntity.stream()
				.map(booking->
					BookingResponseDto.builder()
					.bookingId(booking.getId())
					.roomId(booking.getRoomId())
					.checkInDate(booking.getCheckInDate())
					.checkOutDate(booking.getCheckOutDate())
					.guests(booking.getGuests())
					.totalPrice(booking.getTotalPrice())
					.status(booking.getStatus().name())
					.paymentStatus(booking.getPaymentStatus())
					.bookingReference(booking.getBookingReference())
					.createdAt(booking.getCreatedAt())
					.build())
				.toList();
	}

	public void cancleBooking(Long bookingId) {
		BookingEntity bookingEntity=bookingRepository.findById(bookingId).orElseThrow(()-> new RuntimeException("Boooking Not Found!"));
			bookingEntity.setStatus(BookingStatus.CANCELLED);
			bookingEntity.setPaymentStatus("REFUND PROCESSED!");
			bookingRepository.save(bookingEntity);
	
		
	}

	public Boolean checkAvailability(Long roomId, LocalDate checkIn, LocalDate checkOut) {
		long count = bookingRepository.countOverlappingBookings(
				roomId,
				checkIn,
				checkOut
				);
		
		return count==0;
	}
	
	public Set<Long> getOccupiedRoomIds() {
	    return bookingRepository.findOccupiedBookings(LocalDate.now())
	            .stream()
	            .map(BookingEntity::getRoomId)
	            .collect(Collectors.toSet());
	}
	public Map<Long, Long> getCheckoutMap() {
	    return bookingRepository.findCheckoutBookings(LocalDate.now())
	            .stream()
	            .collect(Collectors.toMap(
	                    BookingEntity::getRoomId,
	                    BookingEntity::getId,
	                    (a, b) -> a
	            ));
	}

	public ResponseApi<?> checkOutMyBooking(Long bookingId) {
		BookingEntity bookingEntity=bookingRepository.findById(bookingId).orElseThrow(()-> new RuntimeException("Booking not found!"));
			bookingEntity.setStatus(BookingStatus.COMPLETED);
			bookingRepository.save(bookingEntity);
		return ResponseApi.builder()
				.success(true)
				.message("Status changed Successfully!")
				.build()
				;
	}

	public Integer getTotalBooking(HttpServletRequest request) {
		 String authHeader = request.getHeader("Authorization");
		 String token=null;
		 if (authHeader != null && authHeader.startsWith("Bearer ")) {

              token = authHeader.substring(7);
		 }

			System.out.println(token);
		 Long id=jwtUtil.extractId(token);
		 List<BookingEntity> list=bookingRepository.findAllByUserId(id);
		
		return list.size();
	}

}
