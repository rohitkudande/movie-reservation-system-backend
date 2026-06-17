package movie_booking_backend.dto;


import lombok.Data;
import java.time.LocalDate;
import java.util.Map;

@Data
public class RevenueReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalRevenue;
    private Integer totalBookings;
    private Integer totalTickets;
    private Map<String, Double> revenueByMovie;
}
