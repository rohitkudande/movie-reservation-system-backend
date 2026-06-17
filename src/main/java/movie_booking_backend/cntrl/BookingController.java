package movie_booking_backend.cntrl;

import movie_booking_backend.dto.BookingRequest;
import movie_booking_backend.dto.PaymentRequest;
import movie_booking_backend.entity.Booking;
import movie_booking_backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Ticket booking APIs")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/create")
    @Operation(summary = "Create a booking", description = "Locks selected seats and creates a pending booking")
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequest request,
                                           Authentication authentication) {
        String userEmail = authentication.getName();
        Booking booking = bookingService.createBooking(request, userEmail);

        Map<String, Object> response = new HashMap<>();
        response.put("bookingReference", booking.getBookingReference());
        response.put("totalPrice", booking.getTotalPrice());
        response.put("status", booking.getStatus());
        response.put("message", "Booking created. Proceed to payment.");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirm booking", description = "Confirms booking after successful payment")
    public ResponseEntity<?> confirmBooking(@Valid @RequestBody PaymentRequest request) {
        Booking booking = bookingService.confirmBooking(request.getBookingReference(),
                request.getRazorpayPaymentId());

        Map<String, Object> response = new HashMap<>();
        response.put("bookingReference", booking.getBookingReference());
        response.put("status", booking.getStatus());
        response.put("message", "Booking confirmed successfully!");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{bookingReference}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable String bookingReference) {
        bookingService.cancelBooking(bookingReference);
        return ResponseEntity.ok(Map.of("message", "Booking cancelled successfully"));
    }

    @GetMapping("/{bookingReference}")
    public ResponseEntity<Booking> getBooking(@PathVariable String bookingReference) {
        return ResponseEntity.ok(bookingService.getBookingByReference(bookingReference));
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getUserBookings(authentication.getName()));
    }
}
