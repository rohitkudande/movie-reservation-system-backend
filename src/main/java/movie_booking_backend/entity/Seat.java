package movie_booking_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "seats", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"showtime_id", "seatNumber"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    @Column(nullable = false)
    private String seatNumber;

    private String rowLetter;

    private Integer seatColumn;

    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;

    private LocalDateTime lockedUntil;

    @ManyToOne
    @JoinColumn(name = "locked_by_user_id")
    private User lockedBy;

    public enum SeatStatus {
        AVAILABLE, LOCKED, BOOKED
    }

    public boolean isLocked() {
        return status == SeatStatus.LOCKED && lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    public boolean isLockExpired() {
        return status == SeatStatus.LOCKED && (lockedUntil == null || lockedUntil.isBefore(LocalDateTime.now()));
    }
}