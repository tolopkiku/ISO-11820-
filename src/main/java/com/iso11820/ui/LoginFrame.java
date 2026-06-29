package com.iso11820.ui;

import com.iso11820.data.DbHelper;
import com.iso11820.services.AppContext;

import javax.swing.*;
import java.awt.*;

/**
 * 登录窗体
 */
public class LoginFrame extends JFrame {

    private JRadioButton rbAdmin;
    private JRadioButton rbExperimenter;
    private JPasswordField txtPassword;
    private JLabel lblError;

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("ISO 11820 建筑材料不燃性试验系统 — 登录");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(new Color(240, 240, 240));
        setLayout(null);

        JLabel titleLabel = new JLabel("ISO 11820 试验系统", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        titleLabel.setBounds(100, 20, 220, 35);
        add(titleLabel);

        JLabel roleLabel = new JLabel("选择角色：");
        roleLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        roleLabel.setBounds(60, 75, 100, 25);
        add(roleLabel);

        rbAdmin = new JRadioButton("管理员 (admin)", true);
        rbAdmin.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        rbAdmin.setBounds(60, 105, 150, 25);
        rbAdmin.setOpaque(false);
        add(rbAdmin);

        rbExperimenter = new JRadioButton("试验员 (experimenter)");
        rbExperimenter.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        rbExperimenter.setBounds(60, 135, 180, 25);
        rbExperimenter.setOpaque(false);
        add(rbExperimenter);

        ButtonGroup group = new ButtonGroup();
        group.add(rbAdmin);
        group.add(rbExperimenter);

        JLabel pwdLabel = new JLabel("访问密码：");
        pwdLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        pwdLabel.setBounds(60, 175, 100, 25);
        add(pwdLabel);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        txtPassword.setBounds(60, 200, 280, 28);
        txtPassword.addActionListener(e -> doLogin());
        add(txtPassword);

        JButton btnLogin = new JButton("登 录");
        btnLogin.setFont(new Font("Microsoft YaHei", Font.BOLD, 11));
        btnLogin.setBounds(60, 240, 280, 38);
        btnLogin.setBackground(new Color(0, 122, 204));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(e -> doLogin());
        add(btnLogin);

        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        lblError.setForeground(Color.RED);
        lblError.setBounds(60, 278, 280, 20);
        add(lblError);
    }

    private void doLogin() {
        String username = rbAdmin.isSelected() ? "admin" : "experimenter";
        String pwd = new String(txtPassword.getPassword()).trim();

        if (pwd.isEmpty()) {
            lblError.setText("请输入密码");
            return;
        }

        DbHelper db = AppContext.getInstance().getDb();
        if (db == null) {
            lblError.setText("数据库连接失败");
            return;
        }

        DbHelper.LoginResult result = db.login(username, pwd);
        if (result.success()) {
            AppContext.getInstance().setCurrentUsername(username);
            AppContext.getInstance().setCurrentUserType(result.userType());
            AppContext.getInstance().setCurrentUserId(result.userId());

            this.dispose();
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
            });
        } else {
            lblError.setText("密码错误，请重新输入");
            txtPassword.selectAll();
            txtPassword.requestFocus();
        }
    }
}