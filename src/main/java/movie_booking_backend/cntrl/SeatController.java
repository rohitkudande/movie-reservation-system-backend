package movie_booking_backend.cntrl;


import movie_booking_backend.entity.Seat;
import movie_booking_backend.repo.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SeatController {

    private final SeatRepository seatRepository;

    @GetMapping("/showtime/{showtimeId}")
    public ResponseEntity<?> getSeatAvailability(@PathVariable Long showtimeId) {
        List<Seat> seats = seatRepository.findByShowtimeId(showtimeId);

        Map<String, Object> response = new HashMap<>();
        response.put("showtimeId", showtimeId);
        response.put("seats", seats);

        long available = seats.stream().filter(s -> s.getStatus() == Seat.SeatStatus.AVAILABLE).count();
        long locked = seats.stream().filter(s -> s.getStatus() == Seat.SeatStatus.LOCKED &&
                s.getLockedUntil() != null && s.getLockedUntil().isAfter(LocalDateTime.now())).count();
        long booked = seats.stream().filter(s -> s.getStatus() == Seat.SeatStatus.BOOKED).count();

        response.put("availableCount", available);
        response.put("lockedCount", locked);
        response.put("bookedCount", booked);

        return ResponseEntity.ok(response);
    }
}
