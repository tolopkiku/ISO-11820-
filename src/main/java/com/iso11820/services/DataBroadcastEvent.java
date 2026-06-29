package com.iso11820.services;

import com.iso11820.models.MasterMessage;
import java.util.*;

/**
 * 数据广播事件
 */
public class DataBroadcastEvent {
    private Map<Integer, Double> temperatures = new HashMap<>();
    private String state = "Idle";
    private int elapsedSeconds;
    private List<MasterMessage> messages = new ArrayList<>();
    private double temperatureDrift;
    private String productId;
    private String testId;

    public Map<Integer, Double> getTemperatures() { return temperatures; }
    public void setTemperatures(Map<Integer, Double> temperatures) { this.temperatures = temperatures; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public int getElapsedSeconds() { return elapsedSeconds; }
    public void setElapsedSeconds(int elapsedSeconds) { this.elapsedSeconds = elapsedSeconds; }

    public List<MasterMessage> getMessages() { return messages; }
    public void setMessages(List<MasterMessage> messages) { this.messages = messages; }

    public double getTemperatureDrift() { return temperatureDrift; }
    public void setTemperatureDrift(double temperatureDrift) { this.temperatureDrift = temperatureDrift; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getTestId() { return testId; }
    public void setTestId(String testId) { this.testId = testId; }
}