package com.iso11820.models;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 校准记录
 */
public class CalibrationRecord {
    private String id = UUID.randomUUID().toString();
    private String calibrationDate = LocalDateTime.now().toString();
    private String calibrationType = "";
    private int apparatusId;
    private String operatorName = "";
    private String temperatureData = "[]";
    private Double uniformityResult;
    private Double maxDeviation;
    private Double averageTemperature;
    private int passedCriteria;
    private String remarks = "";
    private String createdAt = LocalDateTime.now().toString();

    private Double tempA1, tempA2, tempA3;
    private Double tempB1, tempB2, tempB3;
    private Double tempC1, tempC2, tempC3;

    private Double tAvg;
    private Double tAvgAxis1, tAvgAxis2, tAvgAxis3;
    private Double tAvgLevela, tAvgLevelb, tAvgLevelc;
    private Double tDevAxis1, tDevAxis2, tDevAxis3;
    private Double tDevLevela, tDevLevelb, tDevLevelc;
    private Double tAvgDevAxis, tAvgDevLevel;

    private String centerTempData;
    private String memo;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCalibrationDate() { return calibrationDate; }
    public void setCalibrationDate(String calibrationDate) { this.calibrationDate = calibrationDate; }

    public String getCalibrationType() { return calibrationType; }
    public void setCalibrationType(String calibrationType) { this.calibrationType = calibrationType; }

    public int getApparatusId() { return apparatusId; }
    public void setApparatusId(int apparatusId) { this.apparatusId = apparatusId; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }

    public String getTemperatureData() { return temperatureData; }
    public void setTemperatureData(String temperatureData) { this.temperatureData = temperatureData; }

    public Double getUniformityResult() { return uniformityResult; }
    public void setUniformityResult(Double uniformityResult) { this.uniformityResult = uniformityResult; }

    public Double getMaxDeviation() { return maxDeviation; }
    public void setMaxDeviation(Double maxDeviation) { this.maxDeviation = maxDeviation; }

    public Double getAverageTemperature() { return averageTemperature; }
    public void setAverageTemperature(Double averageTemperature) { this.averageTemperature = averageTemperature; }

    public int getPassedCriteria() { return passedCriteria; }
    public void setPassedCriteria(int passedCriteria) { this.passedCriteria = passedCriteria; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Double getTempA1() { return tempA1; }
    public void setTempA1(Double tempA1) { this.tempA1 = tempA1; }
    public Double getTempA2() { return tempA2; }
    public void setTempA2(Double tempA2) { this.tempA2 = tempA2; }
    public Double getTempA3() { return tempA3; }
    public void setTempA3(Double tempA3) { this.tempA3 = tempA3; }
    public Double getTempB1() { return tempB1; }
    public void setTempB1(Double tempB1) { this.tempB1 = tempB1; }
    public Double getTempB2() { return tempB2; }
    public void setTempB2(Double tempB2) { this.tempB2 = tempB2; }
    public Double getTempB3() { return tempB3; }
    public void setTempB3(Double tempB3) { this.tempB3 = tempB3; }
    public Double getTempC1() { return tempC1; }
    public void setTempC1(Double tempC1) { this.tempC1 = tempC1; }
    public Double getTempC2() { return tempC2; }
    public void setTempC2(Double tempC2) { this.tempC2 = tempC2; }
    public Double getTempC3() { return tempC3; }
    public void setTempC3(Double tempC3) { this.tempC3 = tempC3; }

    public Double getTAvg() { return tAvg; }
    public void setTAvg(Double tAvg) { this.tAvg = tAvg; }
    public Double getTAvgAxis1() { return tAvgAxis1; }
    public void setTAvgAxis1(Double tAvgAxis1) { this.tAvgAxis1 = tAvgAxis1; }
    public Double getTAvgAxis2() { return tAvgAxis2; }
    public void setTAvgAxis2(Double tAvgAxis2) { this.tAvgAxis2 = tAvgAxis2; }
    public Double getTAvgAxis3() { return tAvgAxis3; }
    public void setTAvgAxis3(Double tAvgAxis3) { this.tAvgAxis3 = tAvgAxis3; }
    public Double getTAvgLevela() { return tAvgLevela; }
    public void setTAvgLevela(Double tAvgLevela) { this.tAvgLevela = tAvgLevela; }
    public Double getTAvgLevelb() { return tAvgLevelb; }
    public void setTAvgLevelb(Double tAvgLevelb) { this.tAvgLevelb = tAvgLevelb; }
    public Double getTAvgLevelc() { return tAvgLevelc; }
    public void setTAvgLevelc(Double tAvgLevelc) { this.tAvgLevelc = tAvgLevelc; }

    public Double getTDevAxis1() { return tDevAxis1; }
    public void setTDevAxis1(Double tDevAxis1) { this.tDevAxis1 = tDevAxis1; }
    public Double getTDevAxis2() { return tDevAxis2; }
    public void setTDevAxis2(Double tDevAxis2) { this.tDevAxis2 = tDevAxis2; }
    public Double getTDevAxis3() { return tDevAxis3; }
    public void setTDevAxis3(Double tDevAxis3) { this.tDevAxis3 = tDevAxis3; }
    public Double getTDevLevela() { return tDevLevela; }
    public void setTDevLevela(Double tDevLevela) { this.tDevLevela = tDevLevela; }
    public Double getTDevLevelb() { return tDevLevelb; }
    public void setTDevLevelb(Double tDevLevelb) { this.tDevLevelb = tDevLevelb; }
    public Double getTDevLevelc() { return tDevLevelc; }
    public void setTDevLevelc(Double tDevLevelc) { this.tDevLevelc = tDevLevelc; }

    public Double getTAvgDevAxis() { return tAvgDevAxis; }
    public void setTAvgDevAxis(Double tAvgDevAxis) { this.tAvgDevAxis = tAvgDevAxis; }
    public Double getTAvgDevLevel() { return tAvgDevLevel; }
    public void setTAvgDevLevel(Double tAvgDevLevel) { this.tAvgDevLevel = tAvgDevLevel; }

    public String getCenterTempData() { return centerTempData; }
    public void setCenterTempData(String centerTempData) { this.centerTempData = centerTempData; }

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
}