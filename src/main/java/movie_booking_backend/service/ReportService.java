package movie_booking_backend.service;


import movie_booking_backend.dto.*;
import movie_booking_backend.entity.Booking;
import movie_booking_backend.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final UserRepository userRepository;
    private final ShowtimeRepository showtimeRepository;

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();

        stats.setTotalUsers(userRepository.count());
        stats.setTotalMovies(movieRepository.count());
        stats.setTotalTheaters(theaterRepository.count());
        stats.setTotalBookings(bookingRepository.count());

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        Double todayRevenue = bookingRepository.sumRevenueByDateRange(todayStart, todayEnd);
        stats.setTodayRevenue(todayRevenue != null ? todayRevenue : 0.0);

        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        Double monthlyRevenue = bookingRepository.sumRevenueByDateRange(monthStart, LocalDateTime.now());
        stats.setMonthlyRevenue(monthlyRevenue != null ? monthlyRevenue : 0.0);

        LocalDateTime yearStart = LocalDate.now().withDayOfYear(1).atStartOfDay();
        Double yearlyRevenue = bookingRepository.sumRevenueByDateRange(yearStart, LocalDateTime.now());
        stats.setYearlyRevenue(yearlyRevenue != null ? yearlyRevenue : 0.0);

        stats.setActiveBookings(bookingRepository.countByStatus(Booking.BookingStatus.CONFIRMED));
        stats.setUpcomingShowtimes(showtimeRepository.countByStartTimeAfter(LocalDateTime.now()));

        return stats;
    }

    public DailyReport getDailyReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        List<Booking> bookings = bookingRepository.findByBookingTimeBetween(start, end);

        DailyReport report = new DailyReport();
        report.setDate(date);
        report.setTotalBookings(bookings.size());
        report.setTotalTicketsSold(bookings.stream().mapToInt(b -> b.getSeats().size()).sum());
        report.setTotalRevenue(bookings.stream().mapToDouble(Booking::getTotalPrice).sum());
        report.setAverageTicketPrice(report.getTotalBookings() > 0 ?
                report.getTotalRevenue() / report.getTotalBookings() : 0.0);

        Map<String, Integer> movieBookings = new HashMap<>();
        for (Booking booking : bookings) {
            String movieTitle = booking.getShowtime().getMovie().getTitle();
            movieBookings.put(movieTitle, movieBookings.getOrDefault(movieTitle, 0) + 1);
        }

        List<MovieBookingCount> topMovies = movieBookings.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(entry -> {
                    MovieBookingCount mbc = new MovieBookingCount();
                    mbc.setMovieTitle(entry.getKey());
                    mbc.setBookingCount(entry.getValue());
                    return mbc;
                })
                .collect(Collectors.toList());

        report.setTopMovies(topMovies);
        return report;
    }

    public MonthlyReport getMonthlyReport(int year, int month) {
        LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        List<Booking> bookings = bookingRepository.findByBookingTimeBetween(start, end);

        MonthlyReport report = new MonthlyReport();
        report.setYear(year);
        report.setMonth(month);
        report.setTotalBookings(bookings.size());
        report.setTotalTicketsSold(bookings.stream().mapToInt(b -> b.getSeats().size()).sum());
        report.setTotalRevenue(bookings.stream().mapToDouble(Booking::getTotalPrice).sum());

        Map<String, Double> dailyRevenue = new LinkedHashMap<>();
        for (int i = 1; i <= LocalDate.of(year, month, 1).lengthOfMonth(); i++) {
            dailyRevenue.put(String.valueOf(i), 0.0);
        }

        for (Booking booking : bookings) {
            String day = String.valueOf(booking.getBookingTime().getDayOfMonth());
            dailyRevenue.put(day, dailyRevenue.getOrDefault(day, 0.0) + booking.getTotalPrice());
        }

        report.setDailyRevenue(dailyRevenue);
        return report;
    }

    public List<MoviePerformanceReport> getMoviePerformanceReport() {
        List<MoviePerformanceReport> reports = new ArrayList<>();
        List<Booking> allBookings = bookingRepository.findAll();

        Map<Long, MoviePerformanceReport> movieMap = new HashMap<>();

        for (Booking booking : allBookings) {
            Long movieId = booking.getShowtime().getMovie().getId();
            String movieTitle = booking.getShowtime().getMovie().getTitle();

            MoviePerformanceReport report = movieMap.getOrDefault(movieId, new MoviePerformanceReport());
            report.setMovieId(movieId);
            report.setMovieTitle(movieTitle);
            report.setTotalBookings(report.getTotalBookings() + 1);
            report.setTotalTicketsSold(report.getTotalTicketsSold() + booking.getSeats().size());
            report.setTotalRevenue(report.getTotalRevenue() + booking.getTotalPrice());

            movieMap.put(movieId, report);
        }

        for (MoviePerformanceReport report : movieMap.values()) {
            report.setOccupancyRate(85.0);
        }

        return new ArrayList<>(movieMap.values());
    }

    public RevenueReport getRevenueReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        List<Booking> bookings = bookingRepository.findByBookingTimeBetween(start, end);

        RevenueReport report = new RevenueReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalRevenue(bookings.stream().mapToDouble(Booking::getTotalPrice).sum());
        report.setTotalBookings(bookings.size());
        report.setTotalTickets(bookings.stream().mapToInt(b -> b.getSeats().size()).sum());

        Map<String, Double> revenueByMovie = new HashMap<>();
        for (Booking booking : bookings) {
            String movieTitle = booking.getShowtime().getMovie().getTitle();
            revenueByMovie.put(movieTitle, revenueByMovie.getOrDefault(movieTitle, 0.0) + booking.getTotalPrice());
        }
        report.setRevenueByMovie(revenueByMovie);

        return report;
    }
}