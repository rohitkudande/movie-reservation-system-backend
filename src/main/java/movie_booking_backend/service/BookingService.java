package movie_booking_backend.service;

import movie_booking_backend.dto.BookingRequest;
import movie_booking_backend.exception.BookingException;
import movie_booking_backend.entity.*;
import movie_booking_backend.repo.BookingRepository;
import movie_booking_backend.repo.ShowtimeRepository;
import movie_booking_backend.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final UserRepository userRepository;
    private final SeatLockService seatLockService;
   // private final EmailService emailService;

    @Transactional
    public Booking createBooking(BookingRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BookingException("User not found"));

        Showtime showtime = showtimeRepository.findById(request.getShowtimeId())
                .orElseThrow(() -> new BookingException("Showtime not found"));

        List<Seat> lockedSeats = seatLockService.lockSeats(request.getSeatIds(), user, request.getShowtimeId());
        double totalPrice = lockedSeats.size() * showtime.getPrice();

        Booking booking = new Booking();
        booking.setBookingReference(generateBookingReference());
        booking.setUser(user);
        booking.setShowtime(showtime);
        booking.setSeats(lockedSeats);
        booking.setTotalPrice(totalPrice);
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setBookingTime(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Created booking {} for user {}", savedBooking.getBookingReference(), userEmail);
        return savedBooking;
    }

    @Transactional
    public Booking confirmBooking(String bookingReference, String paymentId) {
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new BookingException("Booking not found"));

        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new BookingException("Booking is not in pending state");
        }

        List<Long> seatIds = booking.getSeats().stream().map(Seat::getId).toList();
        seatLockService.confirmBookingSeats(seatIds, booking.getUser());

        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setPaymentId(paymentId);

        Booking confirmedBooking = bookingRepository.save(booking);
       // emailService.sendBookingConfirmation(confirmedBooking);

        log.info("Confirmed booking {} with payment {}", bookingReference, paymentId);
        return confirmedBooking;
    }

    @Transactional
    public void cancelBooking(String bookingReference) {
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new BookingException("Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CONFIRMED ||
                booking.getStatus() == Booking.BookingStatus.PENDING) {
            List<Long> seatIds = booking.getSeats().stream().map(Seat::getId).toList();
            seatLockService.releaseSeats(seatIds);
            booking.setStatus(Booking.BookingStatus.CANCELLED);
            bookingRepository.save(booking);
            log.info("Cancelled booking {}", bookingReference);
        } else {
            throw new BookingException("Cannot cancel booking with status: " + booking.getStatus());
        }
    }

    public Booking getBookingByReference(String bookingReference) {
        return bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new BookingException("Booking not found"));
    }

    public List<Booking> getUserBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BookingException("User not found"));
        return bookingRepository.findByUserIdOrderByBookingTimeDesc(user.getId());
    }

    private String generateBookingReference() {
        return "MOVIE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}