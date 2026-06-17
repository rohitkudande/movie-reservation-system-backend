package movie_booking_backend.service;

import movie_booking_backend.entity.Booking;
import movie_booking_backend.entity.Seat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

//@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

  /*  private final JavaMailSender mailSender;

    public void sendBookingConfirmation(Booking booking) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(booking.getUser().getEmail());
            helper.setSubject("Booking Confirmation - " + booking.getBookingReference());

            String seatNumbers = booking.getSeats().stream()
                    .map(Seat::getSeatNumber)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");

            String htmlContent = String.format("""
                <html>
                <body>
                    <h2>Booking Confirmed!</h2>
                    <p>Dear %s,</p>
                    <p>Your booking has been confirmed successfully.</p>
                    <h3>Booking Details:</h3>
                    <ul>
                        <li><b>Booking Reference:</b> %s</li>
                        <li><b>Movie:</b> %s</li>
                        <li><b>Theater:</b> %s</li>
                        <li><b>Show Time:</b> %s</li>
                        <li><b>Seats:</b> %s</li>
                        <li><b>Total Price:</b> ₹%.2f</li>
                    </ul>
                    <p>Thank you for booking with us!</p>
                </body>
                </html>
                """,
                    booking.getUser().getName(),
                    booking.getBookingReference(),
                    booking.getShowtime().getMovie().getTitle(),
                    booking.getShowtime().getTheater().getName(),
                    booking.getShowtime().getStartTime(),
                    seatNumbers,
                    booking.getTotalPrice()
            );

            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Sent confirmation email to {}", booking.getUser().getEmail());
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
        }
    }

    public void sendBookingCancellation(Booking booking, String reason) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(booking.getUser().getEmail());
            helper.setSubject("Booking Cancelled - " + booking.getBookingReference());

            String htmlContent = String.format("""
                <html>
                <body>
                    <h2>Booking Cancelled</h2>
                    <p>Dear %s,</p>
                    <p>Your booking %s has been cancelled.</p>
                    <p><b>Reason:</b> %s</p>
                    <p>Your amount will be refunded within 5-7 business days.</p>
                </body>
                </html>
                """,
                    booking.getUser().getName(),
                    booking.getBookingReference(),
                    reason
            );

            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Sent cancellation email to {}", booking.getUser().getEmail());
        } catch (Exception e) {
            log.error("Failed to send cancellation email: {}", e.getMessage());
        }
    }*/
}
