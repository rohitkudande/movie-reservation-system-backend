package movie_booking_backend.exception;

public class BookingException extends RuntimeException {

    // Constructor with message - THIS IS WHAT YOU NEED
    public BookingException(String message) {
        super(message);
    }

    // Constructor with message and cause
    public BookingException(String message, Throwable cause) {
        super(message, cause);
    }
}
