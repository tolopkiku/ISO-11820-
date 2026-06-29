package com.iso11820.models;

import java.time.LocalDate;

/**
 * 设备信息
 */
public class Apparatus {
    private int apparatusId;
    private String innerNumber;
    private String apparatusName;
    private LocalDate checkDateF;
    private LocalDate checkDateT;
    private String pidPort;
    private String powerPort;
    private Integer constPower;

    public int getApparatusId() { return apparatusId; }
    public void setApparatusId(int apparatusId) { this.apparatusId = apparatusId; }

    public String getInnerNumber() { return innerNumber; }
    public void setInnerNumber(String innerNumber) { this.innerNumber = innerNumber; }

    public String getApparatusName() { return apparatusName; }
    public void setApparatusName(String apparatusName) { this.apparatusName = apparatusName; }

    public LocalDate getCheckDateF() { return checkDateF; }
    public void setCheckDateF(LocalDate checkDateF) { this.checkDateF = checkDateF; }

    public LocalDate getCheckDateT() { return checkDateT; }
    public void setCheckDateT(LocalDate checkDateT) { this.checkDateT = checkDateT; }

    public String getPidPort() { return pidPort; }
    public void setPidPort(String pidPort) { this.pidPort = pidPort; }

    public String getPowerPort() { return powerPort; }
    public void setPowerPort(String powerPort) { this.powerPort = powerPort; }

    public Integer getConstPower() { return constPower; }
    public void setConstPower(Integer constPower) { this.constPower = constPower; }
}