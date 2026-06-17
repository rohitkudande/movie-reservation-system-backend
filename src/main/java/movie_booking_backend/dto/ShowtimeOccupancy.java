package movie_booking_backend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShowtimeOccupancy {
    private Long showtimeId;
    private String movieTitle;
    private String theaterName;
    private LocalDateTime startTime;
    private Integer totalSeats;
    private Long availableSeats;
    private Long lockedSeats;
    private Long bookedSeats;
    private Double occupancyRate;
}