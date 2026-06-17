package movie_booking_backend.cntrl;


import movie_booking_backend.dto.*;
import movie_booking_backend.entity.Booking;
import movie_booking_backend.entity.Movie;
import movie_booking_backend.entity.Theater;
import movie_booking_backend.entity.Showtime;
import movie_booking_backend.entity.User;
import movie_booking_backend.service.AdminService;
import movie_booking_backend.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Administrative APIs (Admin only)")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;
    private final ReportService reportService;

    // Movie Management
    @PostMapping("/movies")
    @Operation(summary = "Add a new movie", description = "Adds a new movie to the system (Admin only)")
    public ResponseEntity<Movie> addMovie(@Valid @RequestBody MovieRequest movieRequest) {
        return ResponseEntity.ok(adminService.addMovie(movieRequest));
    }

    @PutMapping("/movies/{id}")
    public ResponseEntity<Movie> updateMovie(@PathVariable Long id,
                                             @Valid @RequestBody MovieRequest movieRequest) {
        return ResponseEntity.ok(adminService.updateMovie(id, movieRequest));
    }

    @DeleteMapping("/movies/{id}")
    public ResponseEntity<?> deleteMovie(@PathVariable Long id) {
        adminService.deleteMovie(id);
        return ResponseEntity.ok(Map.of("message", "Movie deleted successfully"));
    }

    @PatchMapping("/movies/{id}/status")
    public ResponseEntity<?> toggleMovieStatus(@PathVariable Long id) {
        adminService.toggleMovieStatus(id);
        return ResponseEntity.ok(Map.of("message", "Movie status updated"));
    }

    // Theater Management
    @PostMapping("/theaters")
    public ResponseEntity<Theater> addTheater(@Valid @RequestBody TheaterRequest theaterRequest) {
        return ResponseEntity.ok(adminService.addTheater(theaterRequest));
    }

    @PutMapping("/theaters/{id}")
    public ResponseEntity<Theater> updateTheater(@PathVariable Long id,
                                                 @Valid @RequestBody TheaterRequest theaterRequest) {
        return ResponseEntity.ok(adminService.updateTheater(id, theaterRequest));
    }

    @DeleteMapping("/theaters/{id}")
    public ResponseEntity<?> deleteTheater(@PathVariable Long id) {
        adminService.deleteTheater(id);
        return ResponseEntity.ok(Map.of("message", "Theater deleted successfully"));
    }

    // Showtime Management
    @PostMapping("/showtimes")
    public ResponseEntity<Showtime> addShowtime(@Valid @RequestBody ShowtimeRequest showtimeRequest) {
        return ResponseEntity.ok(adminService.addShowtime(showtimeRequest));
    }

    @PatchMapping("/showtimes/{id}/price")
    public ResponseEntity<?> updateShowtimePrice(@PathVariable Long id,
                                                 @RequestParam Double price) {
        adminService.updateShowtimePrice(id, price);
        return ResponseEntity.ok(Map.of("message", "Price updated successfully"));
    }

    // Booking Management
    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getAllBookings(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(adminService.getAllBookings(status, startDate, endDate));
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancelUserBooking(@PathVariable Long id,
                                               @RequestParam String reason) {
        adminService.cancelUserBooking(id, reason);
        return ResponseEntity.ok(Map.of("message", "Booking cancelled successfully"));
    }

    // User Management
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id,
                                            @RequestParam User.Role role) {
        adminService.updateUserRole(id, role);
        return ResponseEntity.ok(Map.of("message", "User role updated successfully"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }

    // Reports
    @GetMapping("/dashboard/stats")
    @Operation(summary = "Get dashboard statistics", description = "Returns various statistics for admin dashboard")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        return ResponseEntity.ok(reportService.getDashboardStats());
    }

    @GetMapping("/reports/daily")
    public ResponseEntity<DailyReport> getDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reportService.getDailyReport(date));
    }

    @GetMapping("/reports/monthly")
    public ResponseEntity<MonthlyReport> getMonthlyReport(
            @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(reportService.getMonthlyReport(year, month));
    }

    @GetMapping("/reports/movie-performance")
    public ResponseEntity<List<MoviePerformanceReport>> getMoviePerformanceReport() {
        return ResponseEntity.ok(reportService.getMoviePerformanceReport());
    }

    @GetMapping("/seats/showtime/{showtimeId}")
    public ResponseEntity<ShowtimeOccupancy> getShowtimeOccupancy(@PathVariable Long showtimeId) {
        return ResponseEntity.ok(adminService.getShowtimeOccupancy(showtimeId));
    }
}
