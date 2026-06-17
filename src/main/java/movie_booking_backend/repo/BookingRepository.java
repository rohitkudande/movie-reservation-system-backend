package movie_booking_backend.repo;

import movie_booking_backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByUserIdOrderByBookingTimeDesc(Long userId);
    List<Booking> findByStatus(Booking.BookingStatus status);
    List<Booking> findByBookingTimeBetween(LocalDateTime start, LocalDateTime end);
    List<Booking> findByShowtimeIdAndStatus(Long showtimeId, Booking.BookingStatus status);
    List<Booking> findByUserIdAndStatusNot(Long userId, Booking.BookingStatus status);

    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE b.bookingTime BETWEEN :start AND :end AND b.status = 'CONFIRMED'")
    Double sumRevenueByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status")
    Long countByStatus(@Param("status") Booking.BookingStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Booking b SET b.status = 'CANCELLED' WHERE b.bookingReference = :reference AND b.status = 'PENDING'")
    int cancelPendingBooking(@Param("reference") String reference);
}
