package com.roomify.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.roomify.entity.BookingEntity;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

	@Query("""
			SELECT COUNT(b) FROM BookingEntity b 
			WHERE b.roomId = :roomId 
			AND (
			    b.status = com.roomify.entity.BookingStatus.CONFIRMED 
			    OR b.status = com.roomify.entity.BookingStatus.PENDING
			)
			AND (
			    :checkIn < b.checkOutDate 
			    AND :checkOut >= b.checkInDate
			)
			""")
			long countOverlappingBookings(
			        @Param("roomId") Long roomId,
			        @Param("checkIn") LocalDate checkIn,
			        @Param("checkOut") LocalDate checkOut);
	

	List<BookingEntity> findAllByUserId(Long id);
	
	@Query("""
			SELECT b FROM BookingEntity b
			WHERE b.status = 'CONFIRMED'
			AND b.checkInDate <= :today
			AND :today < b.checkOutDate
			""")
			List<BookingEntity> findOccupiedBookings(LocalDate today);
	
	@Query("""
			SELECT b FROM BookingEntity b
			WHERE b.status = 'CONFIRMED'
			AND :today >= b.checkOutDate
			""")
			List<BookingEntity> findCheckoutBookings(LocalDate today);
}
