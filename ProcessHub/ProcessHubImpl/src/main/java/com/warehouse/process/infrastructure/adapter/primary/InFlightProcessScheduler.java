package com.warehouse.process.infrastructure.adapter.primary;

import java.time.Duration;

import org.springframework.context.SmartLifecycle;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import com.warehouse.process.application.port.primary.InFlightProcessPort;

public class InFlightProcessScheduler implements SmartLifecycle {

    private static final int STOP_AFTER_WEB_SERVER_AND_KAFKA = 0;
    private static final int RUNNING_STORE_TIMEOUT_SECONDS = 10;

    private final InFlightProcessPort inFlightProcessPort;
    private final Duration storeInterval;

    private ThreadPoolTaskScheduler taskScheduler;
    private volatile boolean running;

    public InFlightProcessScheduler(final InFlightProcessPort inFlightProcessPort, final Duration storeInterval) {
        this.inFlightProcessPort = inFlightProcessPort;
        this.storeInterval = storeInterval;
    }

    @Override
    public void start() {
        this.taskScheduler = new ThreadPoolTaskScheduler();
        this.taskScheduler.setPoolSize(1);
        this.taskScheduler.setThreadNamePrefix("in-flight-process-");
        this.taskScheduler.setWaitForTasksToCompleteOnShutdown(true);
        this.taskScheduler.setAwaitTerminationSeconds(RUNNING_STORE_TIMEOUT_SECONDS);
        this.taskScheduler.initialize();
        this.taskScheduler.scheduleWithFixedDelay(this.inFlightProcessPort::storeAbandoned, this.storeInterval);
        this.running = true;
    }

    @Override
    public void stop() {
        this.taskScheduler.shutdown();
        this.inFlightProcessPort.storeAll();
        this.running = false;
    }

    @Override
    public boolean isRunning() {
        return this.running;
    }

    @Override
    public int getPhase() {
        return STOP_AFTER_WEB_SERVER_AND_KAFKA;
    }
}
