package com.iso11820.ui;

import com.iso11820.services.TestController.TestResultData;

import javax.swing.*;
import java.awt.*;

/**
 * 试验现象记录对话框
 */
public class PhenomenonDialog extends JDialog {

    private JCheckBox chkFlame;
    private JSpinner spnFlameTime, spnFlameDuration;
    private JLabel lblFlameTime, lblFlameDuration;
    private JSpinner spnPostWeight;
    private JTextArea txtMemo;

    private final TestResultData result;
    private boolean confirmed = false;

    public PhenomenonDialog(Frame owner, TestResultData result) {
        super(owner, "试验现象记录", true);
        this.result = result;
        initComponents();
    }

    public boolean isConfirmed() { return confirmed; }
    public double getPostWeight() { return ((Number) spnPostWeight.getValue()).doubleValue(); }
    public int getFlameTime() { return chkFlame.isSelected() ? (Integer) spnFlameTime.getValue() : 0; }
    public int getFlameDuration() { return chkFlame.isSelected() ? (Integer) spnFlameDuration.getValue() : 0; }
    public String getMemo() { return txtMemo.getText().trim(); }
    public String getPhenoCode() { return chkFlame.isSelected() ? "FLAME" : ""; }

    private void initComponents() {
        setSize(480, 410);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        getContentPane().setBackground(new Color(40, 40, 40));
        setLayout(null);

        int y = 15;

        // 试验摘要
        addSectionLabel("试验摘要", y); y += 30;
        if (result != null) {
            JLabel summaryLabel = new JLabel("总时长: " + result.totalTestTime + " 秒 | 炉温1温升: " +
                String.format("%.1f", result.deltaTf1) + "°C | 样品温升: " + String.format("%.1f", result.deltaTf) + "°C");
            summaryLabel.setForeground(Color.GRAY);
            summaryLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 8));
            summaryLabel.setBounds(160, y, 290, 20);
            add(summaryLabel);
        }
        y += 25;

        // 火焰现象
        y += 5;
        addSectionLabel("火焰现象", y); y += 30;

        chkFlame = new JCheckBox("是否出现持续火焰");
        chkFlame.setForeground(Color.WHITE);
        chkFlame.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        chkFlame.setBounds(160, y, 200, 25);
        chkFlame.setOpaque(false);
        add(chkFlame);
        y += 30;

        lblFlameTime = new JLabel("火焰发生时刻 (秒):");
        lblFlameTime.setForeground(Color.WHITE);
        lblFlameTime.setBounds(20, y, 140, 25);
        lblFlameTime.setEnabled(false);
        add(lblFlameTime);

        spnFlameTime = new JSpinner(new SpinnerNumberModel(0, 0, 3600, 1));
        spnFlameTime.setBounds(160, y, 100, 25);
        spnFlameTime.setEnabled(false);
        add(spnFlameTime);
        y += 30;

        lblFlameDuration = new JLabel("火焰持续时间 (秒):");
        lblFlameDuration.setForeground(Color.WHITE);
        lblFlameDuration.setBounds(20, y, 140, 25);
        lblFlameDuration.setEnabled(false);
        add(lblFlameDuration);

        spnFlameDuration = new JSpinner(new SpinnerNumberModel(0, 0, 3600, 1));
        spnFlameDuration.setBounds(160, y, 100, 25);
        spnFlameDuration.setEnabled(false);
        add(spnFlameDuration);
        y += 30;

        chkFlame.addActionListener(e -> {
            boolean enabled = chkFlame.isSelected();
            lblFlameTime.setEnabled(enabled);
            spnFlameTime.setEnabled(enabled);
            lblFlameDuration.setEnabled(enabled);
            spnFlameDuration.setEnabled(enabled);
        });

        // 质量数据
        y += 5;
        addSectionLabel("质量数据", y); y += 30;

        JLabel postLabel = new JLabel("试验后质量 (g):");
        postLabel.setForeground(Color.WHITE);
        postLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 9));
        postLabel.setBounds(20, y, 140, 25);
        add(postLabel);

        spnPostWeight = new JSpinner(new SpinnerNumberModel(190.0, 0.0, 10000.0, 0.01));
        spnPostWeight.setBounds(160, y, 120, 25);
        spnPostWeight.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        add(spnPostWeight);
        y += 35;

        // 备注
        JLabel memoLabel = new JLabel("备注:");
        memoLabel.setForeground(Color.WHITE);
        memoLabel.setBounds(20, y, 60, 25);
        add(memoLabel);

        txtMemo = new JTextArea();
        txtMemo.setBounds(80, y, 360, 50);
        txtMemo.setBackground(new Color(60, 60, 60));
        txtMemo.setForeground(Color.WHITE);
        txtMemo.setCaretColor(Color.WHITE);
        add(txtMemo);
        y += 60;

        // 保存按钮
        JButton btnSave = new JButton("保存试验记录");
        btnSave.setFont(new Font("Microsoft YaHei", Font.BOLD, 10));
        btnSave.setBounds(140, y + 10, 200, 38);
        btnSave.setBackground(new Color(0, 150, 0));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(e -> {
            if (((Number) spnPostWeight.getValue()).doubleValue() <= 0) {
                JOptionPane.showMessageDialog(this, "请输入有效的试验后质量", "验证错误", JOptionPane.WARNING_MESSAGE);
                return;
            }
            confirmed = true;
            dispose();
        });
        add(btnSave);
    }

    private void addSectionLabel(String text, int y) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN);
        label.setFont(new Font("Microsoft YaHei", Font.BOLD, 10));
        label.setBounds(20, y, 200, 25);
        add(label);
    }
}