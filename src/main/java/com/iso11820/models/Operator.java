package com.iso11820.models;

/**
 * 操作员
 */
public class Operator {
    private String userId;
    private String username;
    private String pwd;
    private String userType; // admin / operator

    public Operator() {}

    public Operator(String userId, String username, String pwd, String userType) {
        this.userId = userId;
        this.username = username;
        this.pwd = pwd;
        this.userType = userType;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPwd() { return pwd; }
    public void setPwd(String pwd) { this.pwd = pwd; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
}