package movie_booking_backend.service;

import movie_booking_backend.dto.*;
import movie_booking_backend.exception.BookingException;
import movie_booking_backend.entity.*;
import movie_booking_backend.repo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final SeatRepository seatRepository;
   // private final EmailService emailService;

    // ==================== MOVIE MANAGEMENT ====================

    @Transactional
    public Movie addMovie(MovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setDuration(request.getDuration());
        movie.setGenre(request.getGenre());
        movie.setLanguage(request.getLanguage());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setRating(request.getRating());
        movie.setIsActive(true);

        Movie savedMovie = movieRepository.save(movie);
        log.info("Admin added new movie: {}", savedMovie.getTitle());
        return savedMovie;
    }

    @Transactional
    public Movie updateMovie(Long id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new BookingException("Movie not found"));

        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setDuration(request.getDuration());
        movie.setGenre(request.getGenre());
        movie.setLanguage(request.getLanguage());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setRating(request.getRating());

        Movie updatedMovie = movieRepository.save(movie);
        log.info("Admin updated movie: {}", updatedMovie.getTitle());
        return updatedMovie;
    }

    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new BookingException("Movie not found"));

        List<Showtime> showtimes = showtimeRepository.findByMovieIdAndStartTimeAfter(id, LocalDateTime.now());
        if (!showtimes.isEmpty()) {
            throw new BookingException("Cannot delete movie with upcoming showtimes");
        }

        movieRepository.delete(movie);
        log.info("Admin deleted movie: {}", movie.getTitle());
    }

    @Transactional
    public void toggleMovieStatus(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new BookingException("Movie not found"));
        movie.setIsActive(!movie.getIsActive());
        movieRepository.save(movie);
    }

    // ==================== THEATER MANAGEMENT ====================

    @Transactional
    public Theater addTheater(TheaterRequest request) {
        Theater theater = new Theater();
        theater.setName(request.getName());
        theater.setLocation(request.getLocation());
        theater.setCity(request.getCity());
        theater.setTotalScreens(request.getTotalScreens());

        Theater savedTheater = theaterRepository.save(theater);
        log.info("Admin added new theater: {}", savedTheater.getName());
        return savedTheater;
    }

    @Transactional
    public Theater updateTheater(Long id, TheaterRequest request) {
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new BookingException("Theater not found"));

        theater.setName(request.getName());
        theater.setLocation(request.getLocation());
        theater.setCity(request.getCity());
        theater.setTotalScreens(request.getTotalScreens());

        Theater updatedTheater = theaterRepository.save(theater);
        log.info("Admin updated theater: {}", updatedTheater.getName());
        return updatedTheater;
    }

    @Transactional
    public void deleteTheater(Long id) {
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new BookingException("Theater not found"));

        List<Showtime> showtimes = showtimeRepository.findByTheaterIdAndStartTimeBetween(
                id, LocalDateTime.now(), LocalDateTime.now().plusMonths(1));
        if (!showtimes.isEmpty()) {
            throw new BookingException("Cannot delete theater with upcoming showtimes");
        }

        theaterRepository.delete(theater);
        log.info("Admin deleted theater: {}", theater.getName());
    }

    // ==================== SHOWTIME MANAGEMENT ====================

    @Transactional
    public Showtime addShowtime(ShowtimeRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new BookingException("Movie not found"));

        Theater theater = theaterRepository.findById(request.getTheaterId())
                .orElseThrow(() -> new BookingException("Theater not found"));

        List<Showtime> overlapping = showtimeRepository.findByTheaterIdAndStartTimeBetween(
                request.getTheaterId(),
                request.getStartTime().minusHours(2),
                request.getEndTime().plusHours(2));

        if (!overlapping.isEmpty()) {
            throw new BookingException("Showtime overlaps with existing showtime");
        }

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setScreenNumber(request.getScreenNumber());
        showtime.setStartTime(request.getStartTime());
        showtime.setEndTime(request.getEndTime());
        showtime.setPrice(request.getPrice());
        showtime.setTotalSeats(100);

        Showtime savedShowtime = showtimeRepository.save(showtime);
        createSeatsForShowtime(savedShowtime);

        log.info("Admin added showtime for movie: {} at theater: {}", movie.getTitle(), theater.getName());
        return savedShowtime;
    }

    // ✅ ADD THIS MISSING METHOD
    @Transactional
    public void updateShowtimePrice(Long id, Double price) {
        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new BookingException("Showtime not found"));
        showtime.setPrice(price);
        showtimeRepository.save(showtime);
        log.info("Admin updated showtime price: {} for ID: {}", price, id);
    }

    @Transactional
    public Showtime updateShowtime(Long id, ShowtimeRequest request) {
        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new BookingException("Showtime not found"));

        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new BookingException("Movie not found"));

        Theater theater = theaterRepository.findById(request.getTheaterId())
                .orElseThrow(() -> new BookingException("Theater not found"));

        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setScreenNumber(request.getScreenNumber());
        showtime.setStartTime(request.getStartTime());
        showtime.setEndTime(request.getEndTime());
        showtime.setPrice(request.getPrice());

        Showtime updatedShowtime = showtimeRepository.save(showtime);
        log.info("Admin updated showtime ID: {}", id);
        return updatedShowtime;
    }

    @Transactional
    public void deleteShowtime(Long id) {
        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new BookingException("Showtime not found"));

        List<Booking> bookings = bookingRepository.findByShowtimeIdAndStatus(id, Booking.BookingStatus.CONFIRMED);
        if (!bookings.isEmpty()) {
            throw new BookingException("Cannot delete showtime with confirmed bookings");
        }

        showtimeRepository.delete(showtime);
        log.info("Admin deleted showtime ID: {}", id);
    }

    private void createSeatsForShowtime(Showtime showtime) {
        String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J"};
        int seatsPerRow = 10;

        for (String row : rows) {
            for (int col = 1; col <= seatsPerRow; col++) {
                Seat seat = new Seat();
                seat.setShowtime(showtime);
                seat.setSeatNumber(row + col);
                seat.setRowLetter(row);
                seat.setSeatColumn(col);
                seat.setStatus(Seat.SeatStatus.AVAILABLE);
                seatRepository.save(seat);
            }
        }
        log.info("Created 100 seats for showtime ID: {}", showtime.getId());
    }

    // ==================== BOOKING MANAGEMENT ====================

    public List<Booking> getAllBookings(String status, LocalDateTime startDate, LocalDateTime endDate) {
        if (status != null) {
            return bookingRepository.findByStatus(Booking.BookingStatus.valueOf(status));
        } else if (startDate != null && endDate != null) {
            return bookingRepository.findByBookingTimeBetween(startDate, endDate);
        }
        return bookingRepository.findAll();
    }

    public Booking getBookingDetails(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingException("Booking not found"));
    }

    @Transactional
    public void cancelUserBooking(Long id, String reason) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingException("Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new BookingException("Booking already cancelled");
        }

        List<Long> seatIds = booking.getSeats().stream()
                .map(Seat::getId)
                .toList();
        seatRepository.releaseSeats(seatIds);

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);

      //  emailService.sendBookingCancellation(booking, reason);
        log.info("Admin cancelled booking: {} for user: {}", booking.getBookingReference(), booking.getUser().getEmail());
    }

    // ==================== USER MANAGEMENT ====================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserDetails(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BookingException("User not found"));
    }

    @Transactional
    public void updateUserRole(Long id, User.Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BookingException("User not found"));
        user.setRole(role);
        userRepository.save(user);
        log.info("Admin updated user role: {} for user: {}", role, user.getEmail());
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BookingException("User not found"));

        List<Booking> activeBookings = bookingRepository.findByUserIdAndStatusNot(id, Booking.BookingStatus.CANCELLED);
        for (Booking booking : activeBookings) {
            cancelUserBooking(booking.getId(), "User account deleted");
        }

        userRepository.delete(user);
        log.info("Admin deleted user: {}", user.getEmail());
    }

    // ==================== SEAT MANAGEMENT ====================

    public ShowtimeOccupancy getShowtimeOccupancy(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new BookingException("Showtime not found"));

        List<Seat> seats = seatRepository.findByShowtimeId(showtimeId);

        long available = seats.stream().filter(s -> s.getStatus() == Seat.SeatStatus.AVAILABLE).count();
        long locked = seats.stream().filter(s -> s.getStatus() == Seat.SeatStatus.LOCKED).count();
        long booked = seats.stream().filter(s -> s.getStatus() == Seat.SeatStatus.BOOKED).count();

        ShowtimeOccupancy occupancy = new ShowtimeOccupancy();
        occupancy.setShowtimeId(showtimeId);
        occupancy.setMovieTitle(showtime.getMovie().getTitle());
        occupancy.setTheaterName(showtime.getTheater().getName());
        occupancy.setStartTime(showtime.getStartTime());
        occupancy.setTotalSeats(seats.size());
        occupancy.setAvailableSeats(available);
        occupancy.setLockedSeats(locked);
        occupancy.setBookedSeats(booked);
        occupancy.setOccupancyRate((double) booked / seats.size() * 100);

        return occupancy;
    }
}