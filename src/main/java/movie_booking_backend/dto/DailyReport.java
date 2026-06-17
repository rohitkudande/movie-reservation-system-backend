package movie_booking_backend.dto;


import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class DailyReport {
    private LocalDate date;
    private Integer totalBookings;
    private Integer totalTicketsSold;
    private Double totalRevenue;
    private Double averageTicketPrice;
    private List<MovieBookingCount> topMovies;
}
