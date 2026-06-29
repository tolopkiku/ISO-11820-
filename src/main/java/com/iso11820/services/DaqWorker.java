package com.iso11820.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * 数据采集服务 —— 每 800ms 运行一次
 */
public class DaqWorker {
    private static final Logger log = LoggerFactory.getLogger(DaqWorker.class);

    private final SensorSimulator simulator;
    private ScheduledExecutorService scheduler;
    private boolean isRunning;
    private Consumer<DataBroadcastEvent> dataBroadcastListener;

    public DaqWorker() {
        this.simulator = new SensorSimulator();
    }

    public SensorSimulator getSimulator() { return simulator; }

    public void setDataBroadcastListener(Consumer<DataBroadcastEvent> listener) {
        this.dataBroadcastListener = listener;
    }

    public void start() {
        if (isRunning) return;
        isRunning = true;
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::onTimerTick, 0, 800, TimeUnit.MILLISECONDS);
    }

    public void stop() {
        isRunning = false;
        if (scheduler != null) {
            scheduler.shutdown();
            scheduler = null;
        }
    }

    private void onTimerTick() {
        if (!isRunning) return;
        try {
            TestController controller = AppContext.getInstance().getTestController();
            if (controller == null) return;

            simulator.update(controller.getCurrentState());
            controller.checkStateTransition(simulator);

            if ("Recording".equals(controller.getCurrentState())) {
                controller.tickRecording(simulator);
            }

            DataBroadcastEvent event = new DataBroadcastEvent();
            event.setTemperatures(simulator.getTemperatures());
            event.setState(controller.getCurrentState());
            event.setElapsedSeconds(controller.getElapsedSeconds());
            event.setTemperatureDrift(simulator.calculateDrift());
            event.setProductId(AppContext.getInstance().getCurrentProductId());
            event.setTestId(AppContext.getInstance().getCurrentTestId());
            event.setMessages(controller.flushMessages());

            if (dataBroadcastListener != null) {
                dataBroadcastListener.accept(event);
            }
        } catch (Exception e) {
            log.error("DaqWorker 定时器异常", e);
        }
    }
}