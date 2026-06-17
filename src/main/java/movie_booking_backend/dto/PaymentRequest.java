package movie_booking_backend.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotBlank
    private String bookingReference;

    @NotBlank
    private String razorpayPaymentId;
}
