package com.iso11820.models;

/**
 * 系统消息
 */
public class MasterMessage {
    private String time;    // HH:mm:ss
    private String message; // 消息内容

    public MasterMessage() {}

    public MasterMessage(String time, String message) {
        this.time = time;
        this.message = message;
    }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}