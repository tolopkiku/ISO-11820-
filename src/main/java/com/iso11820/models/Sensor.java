package com.iso11820.models;

/**
 * 传感器配置
 */
public class Sensor {
    private int sensorId;
    private String sensorName;
    private String dispName;
    private String sensorGroup;
    private String unit = "℃";
    private String discription;
    private String flag = "启用";
    private double signalZero;
    private double signalSpan;
    private double outputZero;
    private double outputSpan;
    private double outputValue;
    private double inputValue;
    private int signalType; // 4 = 数字量

    public int getSensorId() { return sensorId; }
    public void setSensorId(int sensorId) { this.sensorId = sensorId; }

    public String getSensorName() { return sensorName; }
    public void setSensorName(String sensorName) { this.sensorName = sensorName; }

    public String getDispName() { return dispName; }
    public void setDispName(String dispName) { this.dispName = dispName; }

    public String getSensorGroup() { return sensorGroup; }
    public void setSensorGroup(String sensorGroup) { this.sensorGroup = sensorGroup; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getDiscription() { return discription; }
    public void setDiscription(String discription) { this.discription = discription; }

    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }

    public double getSignalZero() { return signalZero; }
    public void setSignalZero(double signalZero) { this.signalZero = signalZero; }

    public double getSignalSpan() { return signalSpan; }
    public void setSignalSpan(double signalSpan) { this.signalSpan = signalSpan; }

    public double getOutputZero() { return outputZero; }
    public void setOutputZero(double outputZero) { this.outputZero = outputZero; }

    public double getOutputSpan() { return outputSpan; }
    public void setOutputSpan(double outputSpan) { this.outputSpan = outputSpan; }

    public double getOutputValue() { return outputValue; }
    public void setOutputValue(double outputValue) { this.outputValue = outputValue; }

    public double getInputValue() { return inputValue; }
    public void setInputValue(double inputValue) { this.inputValue = inputValue; }

    public int getSignalType() { return signalType; }
    public void setSignalType(int signalType) { this.signalType = signalType; }
}