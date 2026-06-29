package com.iso11820.models;

/**
 * 样品信息
 */
public class ProductMaster {
    private String productId;
    private String productName;
    private String specific;
    private double diameter;
    private double height;
    private String flag;

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getSpecific() { return specific; }
    public void setSpecific(String specific) { this.specific = specific; }

    public double getDiameter() { return diameter; }
    public void setDiameter(double diameter) { this.diameter = diameter; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }
}