package com.example.rental_service.scheduler;

import com.example.rental_service.service.OverdueWorker;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
 

@Component
@RequiredArgsConstructor
public class OverdueScheduler {

    private final OverdueWorker overdueWorker;

    @Scheduled(cron = "0 0 1 * * *")
    public void scheduledRun() {
        overdueWorker.processOverdue();
    }
}
