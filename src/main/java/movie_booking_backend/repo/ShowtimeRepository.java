package movie_booking_backend.repo;

import movie_booking_backend.entity.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    List<Showtime> findByMovieIdAndStartTimeAfter(Long movieId, LocalDateTime now);
    List<Showtime> findByTheaterIdAndStartTimeBetween(Long theaterId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(s) FROM Showtime s WHERE s.startTime > :now")
    Long countByStartTimeAfter(@Param("now") LocalDateTime now);
}
