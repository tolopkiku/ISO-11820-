package com.iso11820.models;

import java.time.LocalDate;

/**
 * 试验记录（核心表）
 */
public class TestMaster {
    private String productId;
    private String testId;
    private LocalDate testDate;
    private double ambTemp;
    private double ambHumi;
    private String according = "ISO 11820:2022";
    private String operatorName;
    private String apparatusId;
    private String apparatusName;
    private LocalDate apparatusChkDate;
    private String rptNo;

    private double preWeight;
    private double postWeight;
    private double lostWeight;
    private double lostWeightPer;

    private int totalTestTime;
    private int constPower;
    private String phenoCode = "";
    private int flameTime;
    private int flameDuration;

    private double maxTf1, maxTf2, maxTs, maxTc;
    private int maxTf1Time, maxTf2Time, maxTsTime, maxTcTime;

    private double finalTf1, finalTf2, finalTs, finalTc;
    private int finalTf1Time, finalTf2Time, finalTsTime, finalTcTime;

    private double deltaTf1, deltaTf2, deltaTf, deltaTs, deltaTc;

    private String memo;
    private String flag;

    // Getters and Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getTestId() { return testId; }
    public void setTestId(String testId) { this.testId = testId; }

    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }

    public double getAmbTemp() { return ambTemp; }
    public void setAmbTemp(double ambTemp) { this.ambTemp = ambTemp; }

    public double getAmbHumi() { return ambHumi; }
    public void setAmbHumi(double ambHumi) { this.ambHumi = ambHumi; }

    public String getAccording() { return according; }
    public void setAccording(String according) { this.according = according; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }

    public String getApparatusId() { return apparatusId; }
    public void setApparatusId(String apparatusId) { this.apparatusId = apparatusId; }

    public String getApparatusName() { return apparatusName; }
    public void setApparatusName(String apparatusName) { this.apparatusName = apparatusName; }

    public LocalDate getApparatusChkDate() { return apparatusChkDate; }
    public void setApparatusChkDate(LocalDate apparatusChkDate) { this.apparatusChkDate = apparatusChkDate; }

    public String getRptNo() { return rptNo; }
    public void setRptNo(String rptNo) { this.rptNo = rptNo; }

    public double getPreWeight() { return preWeight; }
    public void setPreWeight(double preWeight) { this.preWeight = preWeight; }

    public double getPostWeight() { return postWeight; }
    public void setPostWeight(double postWeight) { this.postWeight = postWeight; }

    public double getLostWeight() { return lostWeight; }
    public void setLostWeight(double lostWeight) { this.lostWeight = lostWeight; }

    public double getLostWeightPer() { return lostWeightPer; }
    public void setLostWeightPer(double lostWeightPer) { this.lostWeightPer = lostWeightPer; }

    public int getTotalTestTime() { return totalTestTime; }
    public void setTotalTestTime(int totalTestTime) { this.totalTestTime = totalTestTime; }

    public int getConstPower() { return constPower; }
    public void setConstPower(int constPower) { this.constPower = constPower; }

    public String getPhenoCode() { return phenoCode; }
    public void setPhenoCode(String phenoCode) { this.phenoCode = phenoCode; }

    public int getFlameTime() { return flameTime; }
    public void setFlameTime(int flameTime) { this.flameTime = flameTime; }

    public int getFlameDuration() { return flameDuration; }
    public void setFlameDuration(int flameDuration) { this.flameDuration = flameDuration; }

    public double getMaxTf1() { return maxTf1; }
    public void setMaxTf1(double maxTf1) { this.maxTf1 = maxTf1; }
    public double getMaxTf2() { return maxTf2; }
    public void setMaxTf2(double maxTf2) { this.maxTf2 = maxTf2; }
    public double getMaxTs() { return maxTs; }
    public void setMaxTs(double maxTs) { this.maxTs = maxTs; }
    public double getMaxTc() { return maxTc; }
    public void setMaxTc(double maxTc) { this.maxTc = maxTc; }

    public int getMaxTf1Time() { return maxTf1Time; }
    public void setMaxTf1Time(int maxTf1Time) { this.maxTf1Time = maxTf1Time; }
    public int getMaxTf2Time() { return maxTf2Time; }
    public void setMaxTf2Time(int maxTf2Time) { this.maxTf2Time = maxTf2Time; }
    public int getMaxTsTime() { return maxTsTime; }
    public void setMaxTsTime(int maxTsTime) { this.maxTsTime = maxTsTime; }
    public int getMaxTcTime() { return maxTcTime; }
    public void setMaxTcTime(int maxTcTime) { this.maxTcTime = maxTcTime; }

    public double getFinalTf1() { return finalTf1; }
    public void setFinalTf1(double finalTf1) { this.finalTf1 = finalTf1; }
    public double getFinalTf2() { return finalTf2; }
    public void setFinalTf2(double finalTf2) { this.finalTf2 = finalTf2; }
    public double getFinalTs() { return finalTs; }
    public void setFinalTs(double finalTs) { this.finalTs = finalTs; }
    public double getFinalTc() { return finalTc; }
    public void setFinalTc(double finalTc) { this.finalTc = finalTc; }

    public int getFinalTf1Time() { return finalTf1Time; }
    public void setFinalTf1Time(int finalTf1Time) { this.finalTf1Time = finalTf1Time; }
    public int getFinalTf2Time() { return finalTf2Time; }
    public void setFinalTf2Time(int finalTf2Time) { this.finalTf2Time = finalTf2Time; }
    public int getFinalTsTime() { return finalTsTime; }
    public void setFinalTsTime(int finalTsTime) { this.finalTsTime = finalTsTime; }
    public int getFinalTcTime() { return finalTcTime; }
    public void setFinalTcTime(int finalTcTime) { this.finalTcTime = finalTcTime; }

    public double getDeltaTf1() { return deltaTf1; }
    public void setDeltaTf1(double deltaTf1) { this.deltaTf1 = deltaTf1; }
    public double getDeltaTf2() { return deltaTf2; }
    public void setDeltaTf2(double deltaTf2) { this.deltaTf2 = deltaTf2; }
    public double getDeltaTf() { return deltaTf; }
    public void setDeltaTf(double deltaTf) { this.deltaTf = deltaTf; }
    public double getDeltaTs() { return deltaTs; }
    public void setDeltaTs(double deltaTs) { this.deltaTs = deltaTs; }
    public double getDeltaTc() { return deltaTc; }
    public void setDeltaTc(double deltaTc) { this.deltaTc = deltaTc; }

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }

    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }
}