package movie_booking_backend.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class BookingRequest {
    @NotNull
    private Long showtimeId;

    @NotEmpty
    private List<Long> seatIds;
}
