package com.iso11820.services;

import com.iso11820.models.MasterMessage;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 试验控制器 —— 状态机 + 计时器 + 终止条件判断
 */
public class TestController {
    private final List<MasterMessage> messageQueue = new CopyOnWriteArrayList<>();
    private final List<SensorDataPoint> temperatureLog = new CopyOnWriteArrayList<>();
    private final Queue<Double> pidOutputQueue = new LinkedList<>();

    private String currentState = "Idle";
    private int elapsedSeconds;
    private int totalRecordedSeconds;
    private int msAccumulator;

    private String testMode = "Standard";
    private int targetDurationSeconds = 600;
    private int standardDuration = 600;

    private int constPower;

    private double startTf1, startTf2, startTs, startTc;
    private double maxTf1, maxTf2, maxTs, maxTc;
    private int maxTf1Time, maxTf2Time, maxTsTime, maxTcTime;

    private double ambientTemp;
    private double ambientHumi;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public String getCurrentState() { return currentState; }
    public int getElapsedSeconds() { return elapsedSeconds; }
    public int getTotalRecordedSeconds() { return totalRecordedSeconds; }
    public String getTestMode() { return testMode; }
    public void setTestMode(String testMode) { this.testMode = testMode; }
    public int getTargetDurationSeconds() { return targetDurationSeconds; }
    public void setTargetDurationSeconds(int targetDurationSeconds) { this.targetDurationSeconds = targetDurationSeconds; }
    public int getStandardDuration() { return standardDuration; }
    public void setStandardDuration(int standardDuration) { this.standardDuration = standardDuration; }
    public int getConstPower() { return constPower; }
    public double getAmbientTemp() { return ambientTemp; }
    public void setAmbientTemp(double ambientTemp) { this.ambientTemp = ambientTemp; }
    public double getAmbientHumi() { return ambientHumi; }
    public void setAmbientHumi(double ambientHumi) { this.ambientHumi = ambientHumi; }

    // ===== 状态转换 =====

    public boolean startHeating() {
        if (!"Idle".equals(currentState)) return false;
        currentState = "Preparing";
        addMessage("开始升温，系统升温中");
        return true;
    }

    public boolean stopHeating() {
        if (!"Preparing".equals(currentState) && !"Ready".equals(currentState)) return false;
        currentState = "Idle";
        addMessage("停止加热，系统冷却中");
        return true;
    }

    public boolean startRecording() {
        if (!"Ready".equals(currentState)) return false;
        if (!pidOutputQueue.isEmpty()) {
            constPower = (int) pidOutputQueue.stream().mapToDouble(Double::doubleValue).average().orElse(2048);
        } else {
            constPower = AppContext.getInstance().getConfigInt("hardware.constPower", 2048);
        }
        currentState = "Recording";
        elapsedSeconds = 0;
        msAccumulator = 0;
        addMessage("开始记录，计时开始");
        return true;
    }

    public boolean stopRecording() {
        if (!"Recording".equals(currentState)) return false;
        currentState = "Complete";
        totalRecordedSeconds = elapsedSeconds;
        addMessage("用户手动停止记录");
        return true;
    }

    public void completeAndReset() {
        currentState = "Preparing";
        elapsedSeconds = 0;
        msAccumulator = 0;
        pidOutputQueue.clear();
        temperatureLog.clear();
        constPower = 0;
    }

    public void fullStop() {
        currentState = "Idle";
        elapsedSeconds = 0;
        msAccumulator = 0;
        pidOutputQueue.clear();
        temperatureLog.clear();
        constPower = 0;
    }

    // ===== 状态检查 =====

    public void checkStateTransition(SensorSimulator sim) {
        if ("Preparing".equals(currentState)) {
            pidOutputQueue.offer(sim.getTf1());
            while (pidOutputQueue.size() > 600) pidOutputQueue.poll();

            if (sim.getTf1() >= 745 && sim.getTf1() <= 755 && sim.isStable()) {
                currentState = "Ready";
                addMessage("温度已稳定，可以开始记录");
            }
        } else if ("Ready".equals(currentState)) {
            pidOutputQueue.offer(sim.getTf1());
            while (pidOutputQueue.size() > 600) pidOutputQueue.poll();

            if (sim.getTf1() < 745 || sim.getTf1() > 755) {
                currentState = "Preparing";
                sim.setStableCount(0);
                addMessage("温度波动，重新稳定中");
            }
        }
    }

    public void tickRecording(SensorSimulator sim) {
        msAccumulator += 800;
        if (msAccumulator < 1000) return;
        msAccumulator -= 1000;

        elapsedSeconds++;

        SensorDataPoint point = new SensorDataPoint(
            elapsedSeconds, sim.getTf1(), sim.getTf2(), sim.getTs(), sim.getTc(), sim.getTCal()
        );
        temperatureLog.add(point);

        if (sim.getTf1() > maxTf1) { maxTf1 = sim.getTf1(); maxTf1Time = elapsedSeconds; }
        if (sim.getTf2() > maxTf2) { maxTf2 = sim.getTf2(); maxTf2Time = elapsedSeconds; }
        if (sim.getTs() > maxTs) { maxTs = sim.getTs(); maxTsTime = elapsedSeconds; }
        if (sim.getTc() > maxTc) { maxTc = sim.getTc(); maxTcTime = elapsedSeconds; }

        if ("Standard".equals(testMode)) {
            if (elapsedSeconds >= 300 && elapsedSeconds % 60 == 0 && elapsedSeconds < standardDuration) {
                double drift = sim.calculateDrift();
                if (Math.abs(drift) < 2.0) {
                    currentState = "Complete";
                    totalRecordedSeconds = elapsedSeconds;
                    addMessage("满足终止条件，试验结束");
                    return;
                }
            }
            if (elapsedSeconds >= standardDuration) {
                currentState = "Complete";
                totalRecordedSeconds = elapsedSeconds;
                addMessage("记录时间到达 " + standardDuration + " 秒，试验自动结束");
                return;
            }
        } else if ("Fixed".equals(testMode)) {
            if (elapsedSeconds >= targetDurationSeconds) {
                currentState = "Complete";
                totalRecordedSeconds = elapsedSeconds;
                addMessage("记录时间到达设定值，试验自动结束");
                return;
            }
        }
    }

    public void recordStartTemperatures(SensorSimulator sim) {
        startTf1 = sim.getTf1();
        startTf2 = sim.getTf2();
        startTs = sim.getTs();
        startTc = sim.getTc();
        maxTf1 = sim.getTf1();
        maxTf2 = sim.getTf2();
        maxTs = sim.getTs();
        maxTc = sim.getTc();
        maxTf1Time = maxTf2Time = maxTsTime = maxTcTime = 0;
        temperatureLog.clear();
    }

    public TestResultData getTestResult() {
        double finalTf1 = !temperatureLog.isEmpty() ? temperatureLog.get(temperatureLog.size() - 1).temp1 : 0;
        double finalTf2 = !temperatureLog.isEmpty() ? temperatureLog.get(temperatureLog.size() - 1).temp2 : 0;
        double finalTs = !temperatureLog.isEmpty() ? temperatureLog.get(temperatureLog.size() - 1).tempSurface : 0;
        double finalTc = !temperatureLog.isEmpty() ? temperatureLog.get(temperatureLog.size() - 1).tempCenter : 0;

        TestResultData result = new TestResultData();
        result.totalTestTime = totalRecordedSeconds;
        result.constPower = constPower;
        result.maxTf1 = maxTf1; result.maxTf2 = maxTf2; result.maxTs = maxTs; result.maxTc = maxTc;
        result.maxTf1Time = maxTf1Time; result.maxTf2Time = maxTf2Time;
        result.maxTsTime = maxTsTime; result.maxTcTime = maxTcTime;
        result.finalTf1 = finalTf1; result.finalTf2 = finalTf2; result.finalTs = finalTs; result.finalTc = finalTc;
        result.finalTf1Time = totalRecordedSeconds; result.finalTf2Time = totalRecordedSeconds;
        result.finalTsTime = totalRecordedSeconds; result.finalTcTime = totalRecordedSeconds;
        result.deltaTf1 = finalTf1 - startTf1; result.deltaTf2 = finalTf2 - startTf2;
        result.deltaTs = finalTs - startTs; result.deltaTc = finalTc - startTc;
        result.deltaTf = finalTs - startTs;
        result.temperatureLog = new ArrayList<>(temperatureLog);
        return result;
    }

    // ===== 消息管理 =====

    public void addMessage(String message) {
        messageQueue.add(new MasterMessage(LocalTime.now().format(TIME_FMT), message));
    }

    public List<MasterMessage> flushMessages() {
        List<MasterMessage> msgs = new ArrayList<>(messageQueue);
        messageQueue.clear();
        return msgs;
    }

    // ===== 内部类 =====

    public static class SensorDataPoint {
        public int time;
        public double temp1, temp2, tempSurface, tempCenter, tempCalibration;

        public SensorDataPoint() {}

        public SensorDataPoint(int time, double temp1, double temp2, double tempSurface,
                               double tempCenter, double tempCalibration) {
            this.time = time;
            this.temp1 = temp1;
            this.temp2 = temp2;
            this.tempSurface = tempSurface;
            this.tempCenter = tempCenter;
            this.tempCalibration = tempCalibration;
        }
    }

    public static class TestResultData {
        public int totalTestTime;
        public int constPower;
        public double maxTf1, maxTf2, maxTs, maxTc;
        public int maxTf1Time, maxTf2Time, maxTsTime, maxTcTime;
        public double finalTf1, finalTf2, finalTs, finalTc;
        public int finalTf1Time, finalTf2Time, finalTsTime, finalTcTime;
        public double deltaTf1, deltaTf2, deltaTs, deltaTc, deltaTf;
        public List<SensorDataPoint> temperatureLog = new ArrayList<>();
    }
}