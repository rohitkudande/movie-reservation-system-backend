package movie_booking_backend.dto;


import lombok.Data;
import java.util.Map;

@Data
public class MonthlyReport {
    private Integer year;
    private Integer month;
    private Integer totalBookings;
    private Integer totalTicketsSold;
    private Double totalRevenue;
    private Map<String, Double> dailyRevenue;
}
