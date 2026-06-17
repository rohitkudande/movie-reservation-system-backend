package movie_booking_backend.scheduler;

import movie_booking_backend.service.SeatLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SeatLockScheduler {

    private final SeatLockService seatLockService;

    @Scheduled(fixedDelay = 60000)
    public void releaseExpiredSeatLocks() {
        int releasedCount = seatLockService.releaseExpiredLocks();
        if (releasedCount > 0) {
            log.info("Scheduler released {} expired seat locks", releasedCount);
        }
    }
}
