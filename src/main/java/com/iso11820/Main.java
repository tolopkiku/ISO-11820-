package com.iso11820;

import com.iso11820.services.AppContext;
import com.iso11820.ui.LoginFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * 程序入口
 */
public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // 设置 Swing 外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // 使用默认外观
        }

        try {
            // 初始化全局上下文
            AppContext.getInstance().initialize();

            log.info("ISO 11820 仿真系统启动");

            // 启动登录窗体
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        } catch (Exception ex) {
            log.error("系统启动失败", ex);
            JOptionPane.showMessageDialog(null,
                    "系统启动失败: " + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}