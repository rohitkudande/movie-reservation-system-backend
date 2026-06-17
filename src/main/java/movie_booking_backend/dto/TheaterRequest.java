package movie_booking_backend.dto;


import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TheaterRequest {
    @NotBlank(message = "Theater name is required")
    private String name;

    private String location;

    private String city;

    @NotNull(message = "Total screens is required")
    @Min(value = 1, message = "Total screens must be at least 1")
    private Integer totalScreens;
}
