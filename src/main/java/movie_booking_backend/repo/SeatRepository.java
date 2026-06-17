package movie_booking_backend.repo;

import movie_booking_backend.entity.Seat;
import movie_booking_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByShowtimeId(Long showtimeId);
    List<Seat> findByShowtimeIdAndStatus(Long showtimeId, Seat.SeatStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Seat s SET s.status = 'LOCKED', s.lockedUntil = :lockedUntil, s.lockedBy = :user WHERE s.id IN :seatIds AND s.status = 'AVAILABLE'")
    int lockSeats(@Param("seatIds") List<Long> seatIds, @Param("lockedUntil") LocalDateTime lockedUntil, @Param("user") User user);

    @Modifying
    @Transactional
    @Query("UPDATE Seat s SET s.status = 'BOOKED' WHERE s.id IN :seatIds AND s.status = 'LOCKED' AND s.lockedBy = :user")
    int bookSeats(@Param("seatIds") List<Long> seatIds, @Param("user") User user);

    @Modifying
    @Transactional
    @Query("UPDATE Seat s SET s.status = 'AVAILABLE', s.lockedUntil = null, s.lockedBy = null WHERE s.status = 'LOCKED' AND s.lockedUntil < :now")
    int releaseExpiredLocks(@Param("now") LocalDateTime now);

    @Modifying
    @Transactional
    @Query("UPDATE Seat s SET s.status = 'AVAILABLE', s.lockedUntil = null, s.lockedBy = null WHERE s.id IN :seatIds")
    int releaseSeats(@Param("seatIds") List<Long> seatIds);

    List<Seat> findByShowtimeIdAndLockedByAndStatus(Long showtimeId, User user, Seat.SeatStatus status);
}