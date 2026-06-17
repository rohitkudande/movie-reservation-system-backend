package movie_booking_backend.dto;

import lombok.Data;

@Data
public class DashboardStats {
    private Long totalUsers;
    private Long totalMovies;
    private Long totalTheaters;
    private Long totalBookings;
    private Double todayRevenue;
    private Double monthlyRevenue;
    private Double yearlyRevenue;
    private Long activeBookings;
    private Long upcomingShowtimes;
}