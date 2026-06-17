package movie_booking_backend.dto;

import lombok.Data;

@Data
public class MovieBookingCount {
    private String movieTitle;
    private Integer bookingCount;
}
