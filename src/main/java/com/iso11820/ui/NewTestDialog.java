package com.iso11820.ui;

import com.iso11820.models.Apparatus;
import com.iso11820.services.AppContext;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 新建试验对话框
 */
public class NewTestDialog extends JDialog {

    private JTextField txtProductId, txtProductName, txtSpecific, txtDiameter, txtHeight;
    private JTextField txtAmbTemp, txtAmbHumi, txtPreWeight;
    private JComboBox<String> cboTestMode;
    private JSpinner spnCustomMinutes;
    private JLabel lblDeviceInfo;

    private boolean confirmed = false;

    public NewTestDialog(Frame owner) {
        super(owner, "新建试验", true);
        initComponents();
        loadDeviceInfo();
    }

    public boolean isConfirmed() { return confirmed; }
    public String getProductId() { return txtProductId.getText().trim(); }
    public String getTestId() { return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")); }

    private void initComponents() {
        setSize(500, 520);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        getContentPane().setBackground(new Color(40, 40, 40));
        setLayout(null);

        int y = 15;

        // 环境信息
        addSectionLabel("环境信息", y); y += 30;
        y = addField("环境温度 (°C):", y, txtAmbTemp = new JTextField("25.0"));
        y = addField("环境湿度 (%):", y, txtAmbHumi = new JTextField("50.0"));

        // 样品信息
        y += 5;
        addSectionLabel("样品信息", y); y += 30;
        y = addField("样品编号:", y, txtProductId = new JTextField(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-001"));
        y = addField("样品名称:", y, txtProductName = new JTextField("岩棉隔热板"));
        y = addField("规格型号:", y, txtSpecific = new JTextField("100×50×25mm"));
        y = addField("直径 (mm):", y, txtDiameter = new JTextField("45.0"));
        y = addField("高度 (mm):", y, txtHeight = new JTextField("50.0"));

        // 试验参数
        y += 5;
        addSectionLabel("试验参数", y); y += 30;
        y = addField("试验前质量 (g):", y, txtPreWeight = new JTextField("200.0"));

        // 试验时长模式
        JLabel modeLabel = new JLabel("试验时长模式:");
        modeLabel.setForeground(Color.WHITE);
        modeLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        modeLabel.setBounds(20, y, 105, 25);
        add(modeLabel);

        cboTestMode = new JComboBox<>(new String[]{"标准 60 分钟", "自定义分钟"});
        cboTestMode.setBounds(130, y, 150, 25);
        cboTestMode.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        add(cboTestMode);
        y += 30;

        spnCustomMinutes = new JSpinner(new SpinnerNumberModel(30, 1, 600, 1));
        spnCustomMinutes.setBounds(130, y, 100, 25);
        spnCustomMinutes.setEnabled(false);
        add(spnCustomMinutes);

        JLabel minLabel = new JLabel("分钟");
        minLabel.setForeground(Color.WHITE);
        minLabel.setBounds(235, y + 3, 50, 25);
        add(minLabel);

        cboTestMode.addActionListener(e -> spnCustomMinutes.setEnabled(cboTestMode.getSelectedIndex() == 1));
        y += 35;

        // 设备信息
        lblDeviceInfo = new JLabel("设备: 加载中...");
        lblDeviceInfo.setForeground(Color.GRAY);
        lblDeviceInfo.setFont(new Font("Microsoft YaHei", Font.PLAIN, 8));
        lblDeviceInfo.setBounds(130, y, 330, 40);
        add(lblDeviceInfo);
        y += 45;

        // 按钮
        JButton btnCreate = new JButton("创建试验");
        btnCreate.setFont(new Font("Microsoft YaHei", Font.BOLD, 10));
        btnCreate.setBounds(150, y, 200, 35);
        btnCreate.setBackground(new Color(0, 122, 204));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFocusPainted(false);
        btnCreate.addActionListener(e -> doCreate());
        add(btnCreate);
    }

    private void addSectionLabel(String text, int y) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.CYAN);
        label.setFont(new Font("Microsoft YaHei", Font.BOLD, 10));
        label.setBounds(20, y, 200, 25);
        add(label);
    }

    private int addField(String labelText, int y, JTextField textField) {
        JLabel label = new JLabel(labelText);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        label.setBounds(20, y, 105, 25);
        add(label);

        textField.setBounds(130, y, 200, 25);
        textField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        textField.setBackground(new Color(60, 60, 60));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        add(textField);

        return y + 30;
    }

    private void loadDeviceInfo() {
        try {
            Apparatus apparatus = AppContext.getInstance().getDb().getApparatus();
            if (apparatus != null) {
                lblDeviceInfo.setText("<html>设备: " + apparatus.getApparatusName() + " (" + apparatus.getInnerNumber() + ")<br>" +
                    "检定日期: " + apparatus.getCheckDateF() + " 至 " + apparatus.getCheckDateT() + "<br>" +
                    "恒功率值: " + (apparatus.getConstPower() != null ? apparatus.getConstPower() : 2048) + "</html>");
            }
        } catch (Exception ignored) {}
    }

    private void doCreate() {
        if (txtProductId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入样品编号", "验证错误", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double preWeight = Double.parseDouble(txtPreWeight.getText().trim());
            if (preWeight <= 0) throw new NumberFormatException();

            double ambTemp = Double.parseDouble(txtAmbTemp.getText().trim());
            double ambHumi = Double.parseDouble(txtAmbHumi.getText().trim());
            double diameter = Double.parseDouble(txtDiameter.getText().trim());
            double height = Double.parseDouble(txtHeight.getText().trim());

            if (diameter <= 0 || height <= 0) throw new NumberFormatException();

            String productId = getProductId();
            String testId = getTestId();

            var db = AppContext.getInstance().getDb();
            var controller = AppContext.getInstance().getTestController();

            if (controller != null) {
                controller.setAmbientTemp(ambTemp);
                controller.setAmbientHumi(ambHumi);
                if (cboTestMode.getSelectedIndex() == 0) {
                    controller.setTestMode("Standard");
                    controller.setStandardDuration(600);
                } else {
                    controller.setTestMode("Fixed");
                    controller.setTargetDurationSeconds((Integer) spnCustomMinutes.getValue() * 60);
                }
            }

            db.upsertProduct(productId, txtProductName.getText().trim(),
                txtSpecific.getText().trim(), diameter, height);
            db.insertTest(productId, testId,
                AppContext.getInstance().getCurrentUsername(),
                preWeight, ambTemp, ambHumi);

            confirmed = true;
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的数值", "验证错误", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "创建试验失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}