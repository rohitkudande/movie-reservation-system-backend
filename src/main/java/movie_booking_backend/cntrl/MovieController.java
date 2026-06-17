package movie_booking_backend.cntrl;


import movie_booking_backend.entity.Movie;
import movie_booking_backend.entity.Showtime;
import movie_booking_backend.repo.MovieRepository;
import movie_booking_backend.repo.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie management APIs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MovieController {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;

    @GetMapping
    @Operation(summary = "Get all movies", description = "Returns a list of all active movies")
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieRepository.findByIsActiveTrue());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", description = "Returns a single movie by its ID")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        return movieRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/showtimes")
    @Operation(summary = "Get showtimes for a movie", description = "Returns all showtimes for a specific movie")
    public ResponseEntity<List<Showtime>> getMovieShowtimes(@PathVariable Long id) {
        List<Showtime> showtimes = showtimeRepository.findByMovieIdAndStartTimeAfter(id, LocalDateTime.now());
        return ResponseEntity.ok(showtimes);
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Movie>> getMoviesByGenre(@PathVariable String genre) {
        return ResponseEntity.ok(movieRepository.findByGenre(genre));
    }
}
