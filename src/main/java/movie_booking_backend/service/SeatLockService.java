package movie_booking_backend.service;

import movie_booking_backend.exception.BookingException;
import movie_booking_backend.entity.Seat;
import movie_booking_backend.entity.User;
import movie_booking_backend.repo.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatLockService {

    private final SeatRepository seatRepository;

    @Value("${seat.lock.duration:10}")
    private int lockDurationMinutes;

    @Transactional
    public List<Seat> lockSeats(List<Long> seatIds, User user, Long showtimeId) {
        List<Seat> seats = seatRepository.findAllById(seatIds);

        if (seats.size() != seatIds.size()) {
            throw new BookingException("Some seats not found");
        }

        for (Seat seat : seats) {
            if (seat.getStatus() == Seat.SeatStatus.BOOKED) {
                throw new BookingException("Seat " + seat.getSeatNumber() + " is already booked");
            }
            if (seat.getStatus() == Seat.SeatStatus.LOCKED &&
                    seat.getLockedUntil() != null &&
                    seat.getLockedUntil().isAfter(LocalDateTime.now()) &&
                    !seat.getLockedBy().getId().equals(user.getId())) {
                throw new BookingException("Seat " + seat.getSeatNumber() + " is locked by another user");
            }
        }

        LocalDateTime lockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
        int updatedCount = seatRepository.lockSeats(seatIds, lockedUntil, user);

        if (updatedCount != seatIds.size()) {
            throw new BookingException("Failed to lock seats. Some seats may have been taken.");
        }

        log.info("Locked {} seats for user {} until {}", seatIds.size(), user.getEmail(), lockedUntil);
        return seatRepository.findAllById(seatIds);
    }

    @Transactional
    public void confirmBookingSeats(List<Long> seatIds, User user) {
        int updatedCount = seatRepository.bookSeats(seatIds, user);
        if (updatedCount != seatIds.size()) {
            throw new BookingException("Failed to confirm seats. Some seats may have expired.");
        }
        log.info("Confirmed {} seats for user {}", seatIds.size(), user.getEmail());
    }

    @Transactional
    public void releaseSeats(List<Long> seatIds) {
        int releasedCount = seatRepository.releaseSeats(seatIds);
        log.info("Released {} seats", releasedCount);
    }

    @Transactional
    public int releaseExpiredLocks() {
        int releasedCount = seatRepository.releaseExpiredLocks(LocalDateTime.now());
        if (releasedCount > 0) {
            log.info("Released {} expired seat locks", releasedCount);
        }
        return releasedCount;
    }

    public List<Seat> getUserLockedSeats(Long showtimeId, User user) {
        return seatRepository.findByShowtimeIdAndLockedByAndStatus(showtimeId, user, Seat.SeatStatus.LOCKED);
    }
}
