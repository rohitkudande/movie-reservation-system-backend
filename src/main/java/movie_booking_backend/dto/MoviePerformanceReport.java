package movie_booking_backend.dto;


import lombok.Data;

@Data
public class MoviePerformanceReport {
    private Long movieId;
    private String movieTitle;
    private Integer totalBookings = 0;
    private Integer totalTicketsSold = 0;
    private Double totalRevenue = 0.0;
    private Double occupancyRate;
}
