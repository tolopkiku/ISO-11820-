package com.iso11820.services;

import java.util.*;

/**
 * 传感器仿真引擎 —— 生成5个通道的温度数据
 */
public class SensorSimulator {
    private final Random rng = new Random();

    private final double initialFurnaceTemp;
    private final double targetFurnaceTemp;
    private double heatingRatePerSecond;
    private final double tempFluctuation;
    private final double stableThreshold;

    private double tf1, tf2, ts, tc, tCal;
    private int stableCount;
    private final Queue<Double> tf1History = new LinkedList<>();

    public SensorSimulator() {
        AppContext ctx = AppContext.getInstance();
        this.initialFurnaceTemp = ctx.getConfigDouble("simulation.initialFurnaceTemp", 25.0);
        this.targetFurnaceTemp = ctx.getConfigDouble("simulation.targetFurnaceTemp", 750.0);
        this.heatingRatePerSecond = ctx.getConfigDouble("simulation.heatingRatePerSecond", 2.0);
        this.tempFluctuation = ctx.getConfigDouble("simulation.tempFluctuation", 0.5);
        this.stableThreshold = ctx.getConfigDouble("simulation.stableThreshold", 3.0);

        tf1 = initialFurnaceTemp;
        tf2 = initialFurnaceTemp;
        ts = initialFurnaceTemp;
        tc = initialFurnaceTemp;
        tCal = initialFurnaceTemp;
    }

    private double noise() {
        return (rng.nextDouble() * 2 - 1) * tempFluctuation;
    }

    public void update(String state) {
        if ("Idle".equals(state)) {
            // 空闲状态：保持室温，仅加微小噪声
            tf1 = initialFurnaceTemp + noise() * 0.1;
            tf2 = initialFurnaceTemp + noise() * 0.1;
            ts  = initialFurnaceTemp + noise() * 0.1;
            tc  = initialFurnaceTemp + noise() * 0.1;
            tCal = initialFurnaceTemp + noise() * 0.1;
            stableCount = 0;
        } else if ("Preparing".equals(state)) {
            if (tf1 < targetFurnaceTemp - stableThreshold) {
                tf1 += heatingRatePerSecond * 0.8 + noise();
                tf2 += heatingRatePerSecond * 0.8 + noise();
                stableCount = 0;
            } else {
                tf1 = targetFurnaceTemp + noise();
                tf2 = targetFurnaceTemp + noise();
                stableCount++;
            }
            // 样品温度从室温开始逐渐升高，追踪炉温
            double surfaceTarget = Math.min(tf1 * 0.95, 800);
            ts += (surfaceTarget - ts) * 0.05 + noise();
            double centerTarget = Math.min(tf1 * 0.85, 750);
            tc += (centerTarget - tc) * 0.03 + noise();
            tCal = tf1 + noise() * 2;
        } else if ("Ready".equals(state)) {
            tf1 = targetFurnaceTemp + noise();
            tf2 = targetFurnaceTemp + noise();
            stableCount++;
            if (tf1 < 745 || tf1 > 755) stableCount = 0;
            // 样品温度继续追踪炉温
            double surfaceTarget = Math.min(tf1 * 0.95, 800);
            ts += (surfaceTarget - ts) * 0.05 + noise();
            double centerTarget = Math.min(tf1 * 0.85, 750);
            tc += (centerTarget - tc) * 0.03 + noise();
            tCal = tf1 + noise() * 2;
        } else if ("Recording".equals(state)) {
            tf1 = targetFurnaceTemp + noise();
            tf2 = targetFurnaceTemp + noise();
            double surfaceTarget = Math.min(tf1 * 0.95, 800);
            ts += (surfaceTarget - ts) * 0.02 + noise();
            double centerTarget = Math.min(tf1 * 0.85, 750);
            tc += (centerTarget - tc) * 0.01 + noise();
            tCal = tf1 + noise() * 2;
        } else if ("Cooling".equals(state)) {
            tf1 -= 0.5 + noise() * 0.1;
            tf2 -= 0.5 + noise() * 0.1;
            ts = tf1 * 0.3 + noise();
            tc = tf1 * 0.25 + noise();
            tCal = tf1 + noise() * 2;
        }

        tf1 = Math.max(tf1, 0);
        tf2 = Math.max(tf2, 0);
        ts = Math.max(ts, 0);
        tc = Math.max(tc, 0);
        tCal = Math.max(tCal, 0);

        tf1History.offer(tf1);
        while (tf1History.size() > 600) tf1History.poll();
    }

    public double calculateDrift() {
        if (tf1History.size() < 10) return 0;
        double[] data = tf1History.stream().mapToDouble(Double::doubleValue).toArray();
        double[] x = new double[data.length];
        for (int i = 0; i < data.length; i++) x[i] = i;

        // 使用 Apache Commons Math 做线性回归
        org.apache.commons.math3.stat.regression.SimpleRegression reg = new org.apache.commons.math3.stat.regression.SimpleRegression();
        for (int i = 0; i < data.length; i++) {
            reg.addData(x[i], data[i]);
        }
        return reg.getSlope() * 750; // 转换为 °C/10min
    }

    public void reset() {
        tf1 = initialFurnaceTemp;
        tf2 = initialFurnaceTemp;
        ts = initialFurnaceTemp;
        tc = initialFurnaceTemp;
        tCal = initialFurnaceTemp;
        stableCount = 0;
        tf1History.clear();
    }

    public Map<Integer, Double> getTemperatures() {
        Map<Integer, Double> temps = new HashMap<>();
        temps.put(0, tf1);
        temps.put(1, tf2);
        temps.put(2, ts);
        temps.put(3, tc);
        temps.put(16, tCal);
        return temps;
    }

    public void setHeatingRate(double rate) { this.heatingRatePerSecond = rate; }

    // Getters
    public double getTf1() { return tf1; }
    public double getTf2() { return tf2; }
    public double getTs() { return ts; }
    public double getTc() { return tc; }
    public double getTCal() { return tCal; }
    public int getStableCount() { return stableCount; }
    public void setStableCount(int stableCount) { this.stableCount = stableCount; }
    public boolean isStable() { return stableCount > 3; }
}