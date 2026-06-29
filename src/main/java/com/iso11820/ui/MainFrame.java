package com.iso11820.ui;

import com.iso11820.data.DbHelper;
import com.iso11820.models.CalibrationRecord;
import com.iso11820.models.TestMaster;
import com.iso11820.services.*;
import com.iso11820.services.TestController.SensorDataPoint;
import com.iso11820.services.TestController.TestResultData;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.*;

/**
 * 主窗体
 */
public class MainFrame extends JFrame {

    private TestController controller;
    private DaqWorker daqWorker;

    // 温度显示
    private JLabel lblTf1, lblTf2, lblTs, lblTc, lblTCal;
    private JLabel lblTimer, lblStatus, lblDrift, lblProductId;

    // 按钮
    private JButton btnNewTest, btnStartHeat, btnStopHeat, btnStartRecord, btnStopRecord;
    private JButton btnPhenomenon, btnExportExcel, btnExportPdf;

    // 升温速度
    private JSlider sliderHeatRate;
    private JLabel lblHeatRate;

    // 图表
    private XYSeries seriesTf1, seriesTf2, seriesTs, seriesTc;
    private ChartPanel chartPanel1, chartPanel2;
    private int plotTimeCounter;

    // 消息日志
    private JTextArea txtLog;

    // 历史查询
    private JTable tblHistory;
    private DefaultTableModel historyModel;
    private JTextField txtQueryProductId;
    private JComboBox<String> cboQueryOperator;
    private javax.swing.JSpinner spnFromDate, spnToDate;

    // 校准
    private JLabel lblCalTemp;
    private JTable tblCalHistory;
    private DefaultTableModel calModel;

    // 缓存
    private TestResultData pendingResult;

    public MainFrame() {
        initComponents();
        initController();
    }

    private void initController() {
        controller = new TestController();
        controller.addMessage("系统初始化，操作员：" + AppContext.getInstance().getCurrentUsername());
        AppContext.getInstance().setTestController(controller);

        daqWorker = new DaqWorker();
        daqWorker.setDataBroadcastListener(this::onDataBroadcast);
        daqWorker.start();
        AppContext.getInstance().setDaqWorker(daqWorker);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                daqWorker.stop();
            }
        });

        updateButtonStates();
    }

    private void initComponents() {
        setTitle("ISO 11820 建筑材料不燃性试验仿真系统");
        setSize(1280, 950);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1024, 800));
        getContentPane().setBackground(new Color(30, 30, 30));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));

        tabbedPane.addTab("试验控制", buildTestControlTab());
        tabbedPane.addTab("记录查询", buildHistoryTab());
        tabbedPane.addTab("设备校准", buildCalibrationTab());

        // 切换到记录查询时自动刷新
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                doQuery();
            }
        });

        // 设置内容首选尺寸，确保滚动条能正确计算
        tabbedPane.setPreferredSize(new Dimension(1260, 910));

        JScrollPane scrollPane = new JScrollPane(tabbedPane);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        setContentPane(scrollPane);
    }

    // ===== Tab 1: 试验控制 =====
    private JPanel buildTestControlTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(30, 30, 30));

        // ===== 左面板：实时数据 + 操作按钮 =====
        JPanel leftPanel = new JPanel(null);
        leftPanel.setBounds(10, 10, 340, 880);
        leftPanel.setBackground(new Color(22, 22, 22));
        leftPanel.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));

        // --- 温度显示区 ---
        JPanel tempPanel = new JPanel(null);
        tempPanel.setBounds(5, 5, 330, 225);
        tempPanel.setBackground(new Color(22, 22, 22));
        tempPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            "实时温度", 0, 0,
            new Font("Microsoft YaHei", Font.BOLD, 10), new Color(200, 200, 200)));

        lblTf1 = new JLabel("0.0 °C"); lblTf2 = new JLabel("0.0 °C");
        lblTs  = new JLabel("0.0 °C"); lblTc  = new JLabel("0.0 °C"); lblTCal = new JLabel("0.0 °C");

        addTempCard(tempPanel, "炉温1", lblTf1,  Color.ORANGE, 5,   18, 155, 65);
        addTempCard(tempPanel, "炉温2", lblTf2,  Color.ORANGE, 170, 18, 155, 65);
        addTempCard(tempPanel, "表面温", lblTs,  Color.CYAN,   5,   90, 155, 65);
        addTempCard(tempPanel, "中心温", lblTc,  Color.GREEN,  170, 90, 155, 65);
        addTempCard(tempPanel, "校准温", lblTCal, Color.YELLOW, 5,  162, 320, 46);

        leftPanel.add(tempPanel);

        // --- 状态信息区 ---
        JPanel infoPanel = new JPanel(null);
        infoPanel.setBounds(5, 235, 330, 115);
        infoPanel.setBackground(new Color(22, 22, 22));
        infoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            "试验状态", 0, 0,
            new Font("Microsoft YaHei", Font.BOLD, 10), new Color(200, 200, 200)));

        lblStatus    = createInfoLabel("状态: 空闲",           10, 18);
        lblTimer     = createInfoLabel("计时: 0 秒",           10, 42);
        lblDrift     = createInfoLabel("温漂: 0.00 °C/10min",  10, 66);
        lblProductId = createInfoLabel("样品: —",              10, 90);
        infoPanel.add(lblStatus); infoPanel.add(lblTimer);
        infoPanel.add(lblDrift); infoPanel.add(lblProductId);
        leftPanel.add(infoPanel);

        // --- 升温速度调节 ---
        JPanel ratePanel = new JPanel(null);
        ratePanel.setBounds(5, 355, 330, 50);
        ratePanel.setBackground(new Color(22, 22, 22));
        ratePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            "升温速度", 0, 0,
            new Font("Microsoft YaHei", Font.BOLD, 10), new Color(200, 200, 200)));

        sliderHeatRate = new JSlider(1, 20, 4); // 0.5 ~ 10.0 °C/s, 默认 2.0
        sliderHeatRate.setBounds(5, 18, 240, 25);
        sliderHeatRate.setBackground(new Color(22, 22, 22));
        sliderHeatRate.setForeground(new Color(200, 200, 200));
        ratePanel.add(sliderHeatRate);

        lblHeatRate = new JLabel("2.0 °C/s");
        lblHeatRate.setForeground(new Color(255, 200, 100));
        lblHeatRate.setFont(new Font("Consolas", Font.BOLD, 11));
        lblHeatRate.setBounds(250, 18, 75, 25);
        ratePanel.add(lblHeatRate);

        sliderHeatRate.addChangeListener(e -> {
            double rate = sliderHeatRate.getValue() * 0.5;
            lblHeatRate.setText(String.format("%.1f °C/s", rate));
            if (daqWorker != null) {
                daqWorker.getSimulator().setHeatingRate(rate);
            }
        });
        leftPanel.add(ratePanel);

        // --- 操作按钮区 ---
        JPanel btnPanel = new JPanel(null);
        btnPanel.setBounds(5, 410, 330, 185);
        btnPanel.setBackground(new Color(22, 22, 22));
        btnPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            "操作控制", 0, 0,
            new Font("Microsoft YaHei", Font.BOLD, 10), new Color(200, 200, 200)));

        btnNewTest     = createButton("新建试验",   5,  18, 155, 32, new Color(0, 150, 0),   e -> doNewTest());
        btnStartHeat   = createButton("开始升温",   170, 18, 155, 32, new Color(200, 100, 0), e -> doStartHeat());
        btnStopHeat    = createButton("停止升温",   5,  55, 155, 32, new Color(180, 0, 0),   e -> doStopHeat());
        btnStartRecord = createButton("开始记录",   170, 55, 155, 32, new Color(0, 100, 200), e -> doStartRecord());
        btnStopRecord  = createButton("停止记录",   5,  92, 155, 32, new Color(180, 0, 0),   e -> doStopRecord());
        btnPhenomenon  = createButton("试验记录",   170, 92, 155, 32, new Color(0, 120, 120), e -> doPhenomenon());
        btnExportExcel = createButton("导出Excel",  5,  129, 155, 32, new Color(80, 80, 80),  e -> doExportExcel());
        btnExportPdf   = createButton("导出PDF",    170, 129, 155, 32, new Color(80, 80, 80),  e -> doExportPdf());

        for (JButton btn : new JButton[]{btnNewTest, btnStartHeat, btnStopHeat, btnStartRecord, btnStopRecord,
                btnPhenomenon, btnExportExcel, btnExportPdf}) {
            btnPanel.add(btn);
        }
        leftPanel.add(btnPanel);

        // --- 系统消息区 ---
        JPanel logPanel = new JPanel(null);
        logPanel.setBounds(5, 600, 330, 275);
        logPanel.setBackground(new Color(22, 22, 22));
        logPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            "系统消息", 0, 0,
            new Font("Microsoft YaHei", Font.BOLD, 10), new Color(200, 200, 200)));

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setBackground(new Color(15, 15, 15));
        txtLog.setForeground(new Color(200, 200, 200));
        txtLog.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        txtLog.setLineWrap(true);
        txtLog.setWrapStyleWord(true);
        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBounds(5, 18, 320, 290);
        logScroll.setBorder(null);
        logPanel.add(logScroll);
        leftPanel.add(logPanel);

        panel.add(leftPanel);

        // ===== 右面板：温度曲线 =====
        JPanel rightPanel = new JPanel(null);
        rightPanel.setBounds(360, 10, 900, 880);
        rightPanel.setBackground(new Color(22, 22, 22));
        rightPanel.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));

        // 图表1：炉温1 + 炉温2
        seriesTf1 = new XYSeries("炉温1");
        seriesTf2 = new XYSeries("炉温2");

        XYSeriesCollection dataset1 = new XYSeriesCollection();
        dataset1.addSeries(seriesTf1);
        dataset1.addSeries(seriesTf2);

        JFreeChart chart1 = ChartFactory.createXYLineChart("炉温曲线", "时间 (秒)", "温度 (°C)", dataset1,
            PlotOrientation.VERTICAL, true, true, false);
        chart1.setBackgroundPaint(new Color(30, 30, 30));
        chart1.getTitle().setPaint(new Color(220, 220, 220));

        XYPlot plot1 = chart1.getXYPlot();
        plot1.setBackgroundPaint(new Color(22, 22, 22));
        plot1.setDomainGridlinePaint(new Color(60, 60, 60));
        plot1.setRangeGridlinePaint(new Color(60, 60, 60));
        plot1.getDomainAxis().setLabelPaint(new Color(180, 180, 180));
        plot1.getDomainAxis().setTickLabelPaint(new Color(180, 180, 180));
        plot1.getRangeAxis().setLabelPaint(new Color(180, 180, 180));
        plot1.getRangeAxis().setTickLabelPaint(new Color(180, 180, 180));
        plot1.getRangeAxis().setAutoRange(true);
        plot1.getRangeAxis().setAutoRangeMinimumSize(30);
        plot1.getRangeAxis().setLowerMargin(0.08);
        plot1.getRangeAxis().setUpperMargin(0.08);
        ((org.jfree.chart.axis.NumberAxis) plot1.getRangeAxis()).setAutoRangeIncludesZero(false);
        ((org.jfree.chart.axis.NumberAxis) plot1.getDomainAxis()).setTickUnit(new org.jfree.chart.axis.NumberTickUnit(25));

        XYLineAndShapeRenderer renderer1 = new XYLineAndShapeRenderer();
        renderer1.setSeriesPaint(0, new Color(255, 165, 0));
        renderer1.setSeriesPaint(1, new Color(255, 140, 0));
        for (int i = 0; i < 2; i++) {
            renderer1.setSeriesShapesVisible(i, false);
            renderer1.setSeriesStroke(i, new BasicStroke(2.0f));
        }
        plot1.setRenderer(renderer1);

        Font chartFont1 = new Font("Microsoft YaHei", Font.PLAIN, 12);
        chart1.getTitle().setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        chart1.getLegend().setItemFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
        plot1.getDomainAxis().setLabelFont(chartFont1);
        plot1.getDomainAxis().setTickLabelFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        plot1.getRangeAxis().setLabelFont(chartFont1);
        plot1.getRangeAxis().setTickLabelFont(new Font("Microsoft YaHei", Font.PLAIN, 10));

        chartPanel1 = new ChartPanel(chart1);
        chartPanel1.setBounds(5, 5, 890, 430);
        chartPanel1.setBackground(new Color(30, 30, 30));
        rightPanel.add(chartPanel1);

        // 图表2：表面温 + 中心温
        seriesTs = new XYSeries("表面温");
        seriesTc = new XYSeries("中心温");

        XYSeriesCollection dataset2 = new XYSeriesCollection();
        dataset2.addSeries(seriesTs);
        dataset2.addSeries(seriesTc);

        JFreeChart chart2 = ChartFactory.createXYLineChart("样品温度曲线", "时间 (秒)", "温度 (°C)", dataset2,
            PlotOrientation.VERTICAL, true, true, false);
        chart2.setBackgroundPaint(new Color(30, 30, 30));
        chart2.getTitle().setPaint(new Color(220, 220, 220));

        XYPlot plot2 = chart2.getXYPlot();
        plot2.setBackgroundPaint(new Color(22, 22, 22));
        plot2.setDomainGridlinePaint(new Color(60, 60, 60));
        plot2.setRangeGridlinePaint(new Color(60, 60, 60));
        plot2.getDomainAxis().setLabelPaint(new Color(180, 180, 180));
        plot2.getDomainAxis().setTickLabelPaint(new Color(180, 180, 180));
        plot2.getRangeAxis().setLabelPaint(new Color(180, 180, 180));
        plot2.getRangeAxis().setTickLabelPaint(new Color(180, 180, 180));
        plot2.getRangeAxis().setAutoRange(true);
        plot2.getRangeAxis().setAutoRangeMinimumSize(50);
        plot2.getRangeAxis().setLowerMargin(0.08);
        plot2.getRangeAxis().setUpperMargin(0.08);
        ((org.jfree.chart.axis.NumberAxis) plot2.getRangeAxis()).setAutoRangeIncludesZero(false);
        ((org.jfree.chart.axis.NumberAxis) plot2.getDomainAxis()).setTickUnit(new org.jfree.chart.axis.NumberTickUnit(25));

        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        renderer2.setSeriesPaint(0, new Color(0, 255, 255));
        renderer2.setSeriesPaint(1, new Color(0, 255, 0));
        for (int i = 0; i < 2; i++) {
            renderer2.setSeriesShapesVisible(i, false);
            renderer2.setSeriesStroke(i, new BasicStroke(2.0f));
        }
        plot2.setRenderer(renderer2);

        Font chartFont2 = new Font("Microsoft YaHei", Font.PLAIN, 12);
        chart2.getTitle().setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        chart2.getLegend().setItemFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
        plot2.getDomainAxis().setLabelFont(chartFont2);
        plot2.getDomainAxis().setTickLabelFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        plot2.getRangeAxis().setLabelFont(chartFont2);
        plot2.getRangeAxis().setTickLabelFont(new Font("Microsoft YaHei", Font.PLAIN, 10));

        chartPanel2 = new ChartPanel(chart2);
        chartPanel2.setBounds(5, 445, 890, 430);
        chartPanel2.setBackground(new Color(30, 30, 30));
        rightPanel.add(chartPanel2);

        panel.add(rightPanel);

        return panel;
    }

    private void addTempCard(JPanel parent, String title, JLabel valueLabel, Color color,
                             int x, int y, int w, int h) {
        JPanel card = new JPanel(null);
        card.setBounds(x, y, w, h);
        card.setBackground(new Color(35, 35, 35));
        card.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));

        JLabel nameLabel = new JLabel(title);
        nameLabel.setForeground(color);
        nameLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        nameLabel.setBounds(3, 2, w - 6, 16);
        card.add(nameLabel);

        int fontSize = (h >= 65) ? 22 : 18;
        valueLabel.setFont(new Font("Consolas", Font.BOLD, fontSize));
        valueLabel.setForeground(color);
        valueLabel.setBounds(3, 18, w - 6, h - 22);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(valueLabel);

        parent.add(card);
    }

    // ===== Tab 2: 记录查询 =====
    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(30, 30, 30));

        JPanel filterPanel = new JPanel(null);
        filterPanel.setBounds(10, 10, 1240, 50);
        filterPanel.setBackground(new Color(20, 20, 20));
        filterPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        addFilterLabel(filterPanel, "开始日期:", 10);
        spnFromDate = new javax.swing.JSpinner(new SpinnerDateModel());
        spnFromDate.setEditor(new JSpinner.DateEditor(spnFromDate, "yyyy-MM-dd"));
        spnFromDate.setBounds(80, 12, 130, 25);
        spnFromDate.setValue(java.sql.Date.valueOf(LocalDate.now().minusDays(30))); // 默认查最近30天
        filterPanel.add(spnFromDate);

        addFilterLabel(filterPanel, "结束日期:", 220);
        spnToDate = new javax.swing.JSpinner(new SpinnerDateModel());
        spnToDate.setEditor(new JSpinner.DateEditor(spnToDate, "yyyy-MM-dd"));
        spnToDate.setBounds(280, 12, 130, 25);
        spnToDate.setValue(new Date());
        filterPanel.add(spnToDate);

        addFilterLabel(filterPanel, "样品编号:", 430);
        txtQueryProductId = new JTextField();
        txtQueryProductId.setBounds(500, 12, 120, 25);
        filterPanel.add(txtQueryProductId);

        addFilterLabel(filterPanel, "操作员:", 630);
        cboQueryOperator = new JComboBox<>();
        cboQueryOperator.setBounds(690, 12, 120, 25);
        filterPanel.add(cboQueryOperator);

        JButton btnQuery = new JButton("查询");
        btnQuery.setBounds(820, 10, 80, 30);
        btnQuery.setBackground(new Color(0, 122, 204));
        btnQuery.setForeground(Color.WHITE);
        btnQuery.setFocusPainted(false);
        btnQuery.addActionListener(e -> doQuery());
        filterPanel.add(btnQuery);

        JButton btnQueryExport = new JButton("导出Excel");
        btnQueryExport.setBounds(910, 10, 100, 30);
        btnQueryExport.setBackground(new Color(80, 80, 80));
        btnQueryExport.setForeground(Color.WHITE);
        btnQueryExport.setFocusPainted(false);
        btnQueryExport.addActionListener(e -> doQueryExport());
        filterPanel.add(btnQueryExport);

        panel.add(filterPanel);

        // 加载操作员列表
        try {
            List<String> ops = AppContext.getInstance().getDb().getOperators();
            cboQueryOperator.addItem("(全部)");
            for (String op : ops) cboQueryOperator.addItem(op);
            cboQueryOperator.setSelectedIndex(0);
        } catch (Exception ignored) {}

        historyModel = new DefaultTableModel(new String[]{"试验ID", "样品编号", "试验日期", "操作员", "失重率(%)", "温升(°C)", "时长(秒)", "状态"}, 0);
        tblHistory = new JTable(historyModel);
        tblHistory.setBackground(new Color(35, 35, 35));
        tblHistory.setForeground(Color.WHITE);
        tblHistory.setGridColor(new Color(60, 60, 60));
        tblHistory.setRowHeight(25);
        tblHistory.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) showTestDetail();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblHistory);
        scrollPane.setBounds(10, 70, 1240, 670);
        panel.add(scrollPane);

        return panel;
    }

    // ===== Tab 3: 设备校准 =====
    private JPanel buildCalibrationTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(30, 30, 30));

        JPanel calPanel = new JPanel(null);
        calPanel.setBounds(10, 10, 1240, 100);
        calPanel.setBackground(new Color(20, 20, 20));
        calPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        JLabel calTitle = new JLabel("校准温度通道");
        calTitle.setForeground(Color.YELLOW);
        calTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, 10));
        calTitle.setBounds(10, 10, 150, 25);
        calPanel.add(calTitle);

        lblCalTemp = new JLabel("0.0 °C");
        lblCalTemp.setForeground(Color.YELLOW);
        lblCalTemp.setFont(new Font("Consolas", Font.BOLD, 36));
        lblCalTemp.setBounds(10, 40, 300, 55);
        calPanel.add(lblCalTemp);

        JButton btnCalRecord = new JButton("记录校准数据");
        btnCalRecord.setBounds(350, 30, 130, 35);
        btnCalRecord.setBackground(new Color(0, 122, 204));
        btnCalRecord.setForeground(Color.WHITE);
        btnCalRecord.setFocusPainted(false);
        btnCalRecord.addActionListener(e -> doCalRecord());
        calPanel.add(btnCalRecord);

        JButton btnCalHistory = new JButton("刷新历史");
        btnCalHistory.setBounds(490, 30, 100, 35);
        btnCalHistory.setBackground(new Color(80, 80, 80));
        btnCalHistory.setForeground(Color.WHITE);
        btnCalHistory.setFocusPainted(false);
        btnCalHistory.addActionListener(e -> loadCalHistory());
        calPanel.add(btnCalHistory);

        panel.add(calPanel);

        calModel = new DefaultTableModel(new String[]{"ID", "日期", "类型", "操作员", "平均温度", "是否通过", "备注"}, 0);
        tblCalHistory = new JTable(calModel);
        tblCalHistory.setBackground(new Color(35, 35, 35));
        tblCalHistory.setForeground(Color.WHITE);
        tblCalHistory.setGridColor(new Color(60, 60, 60));
        tblCalHistory.setRowHeight(25);

        JScrollPane calScroll = new JScrollPane(tblCalHistory);
        calScroll.setBounds(10, 120, 1240, 620);
        panel.add(calScroll);

        return panel;
    }

    // ===== 辅助方法 =====
    private JLabel createInfoLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(200, 200, 200));
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        label.setBounds(x, y, 300, 20);
        return label;
    }

    private JButton createButton(String text, int x, int y, int w, int h, Color color, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        btn.setBounds(x, y, w, h);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.addActionListener(listener);
        return btn;
    }

    private void addFilterLabel(JPanel panel, String text, int x) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        label.setBounds(x, 15, 60, 25);
        panel.add(label);
    }

    // ===== 数据广播 =====
    private void onDataBroadcast(DataBroadcastEvent e) {
        SwingUtilities.invokeLater(() -> {
            try {
                Map<Integer, Double> temps = e.getTemperatures();
                lblTf1.setText(String.format("%.1f °C", temps.getOrDefault(0, 0.0)));
                lblTf2.setText(String.format("%.1f °C", temps.getOrDefault(1, 0.0)));
                lblTs.setText(String.format("%.1f °C", temps.getOrDefault(2, 0.0)));
                lblTc.setText(String.format("%.1f °C", temps.getOrDefault(3, 0.0)));
                lblTCal.setText(String.format("%.1f °C", temps.getOrDefault(16, 0.0)));

                lblCalTemp.setText(String.format("%.1f °C", temps.getOrDefault(16, 0.0)));

                lblStatus.setText("状态: " + getStateText(e.getState()));
                lblTimer.setText("计时: " + e.getElapsedSeconds() + " 秒");
                lblDrift.setText(String.format("温漂: %.2f °C/10min", e.getTemperatureDrift()));
                lblProductId.setText("样品: " + (e.getProductId() != null ? e.getProductId() : "—"));

                updateChart(temps, e.getState());
                updateMessages(e.getMessages());
                updateButtonStates();
                checkCompletion();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private void updateChart(Map<Integer, Double> temps, String state) {
        // 空闲状态不画曲线
        if ("Idle".equals(state)) return;

        plotTimeCounter++;
        int maxTime = plotTimeCounter + 10;
        int minTime = Math.max(0, plotTimeCounter - 750);

        addPoint(seriesTf1, temps.get(0), minTime);
        addPoint(seriesTf2, temps.get(1), minTime);
        addPoint(seriesTs, temps.get(2), minTime);
        addPoint(seriesTc, temps.get(3), minTime);

        chartPanel1.getChart().getXYPlot().getDomainAxis().setRange(minTime, maxTime);
        chartPanel2.getChart().getXYPlot().getDomainAxis().setRange(minTime, maxTime);
        chartPanel1.repaint();
        chartPanel2.repaint();
    }

    private void addPoint(XYSeries series, Double value, int minTime) {
        if (value == null) return;
        series.add(plotTimeCounter, value);
        while (series.getItemCount() > 0 && series.getX(0).doubleValue() < minTime) {
            series.remove(0);
        }
    }

    private void updateMessages(List<com.iso11820.models.MasterMessage> messages) {
        for (var msg : messages) {
            txtLog.append(msg.getTime() + "  " + msg.getMessage() + "\n");
        }
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }

    private String getStateText(String state) {
        return switch (state) {
            case "Idle" -> "空闲";
            case "Preparing" -> "升温中";
            case "Ready" -> "就绪";
            case "Recording" -> "记录中";
            case "Complete" -> "完成";
            default -> state;
        };
    }

    private void updateButtonStates() {
        if (controller == null) return;
        String state = controller.getCurrentState();
        boolean hasPending = pendingResult != null;

        boolean hasUnsaved = false;
        if (!hasPending && AppContext.getInstance().getCurrentTestId() != null) {
            TestMaster test = AppContext.getInstance().getDb().getTest(
                AppContext.getInstance().getCurrentProductId(),
                AppContext.getInstance().getCurrentTestId());
            hasUnsaved = test != null && test.getTotalTestTime() > 0 && !"10000000".equals(test.getFlag());
        }

        btnNewTest.setEnabled("Idle".equals(state) || ("Preparing".equals(state) && !hasUnsaved && !hasPending));
        btnStartHeat.setEnabled("Idle".equals(state));
        btnStopHeat.setEnabled("Preparing".equals(state) || "Ready".equals(state));
        btnStartRecord.setEnabled("Ready".equals(state));
        btnStopRecord.setEnabled("Recording".equals(state));
        btnPhenomenon.setEnabled("Complete".equals(state) || hasPending || hasUnsaved);
        btnExportExcel.setEnabled(hasPending || hasUnsaved);
        btnExportPdf.setEnabled(hasPending || hasUnsaved);
    }

    private void checkCompletion() {
        if ("Complete".equals(controller.getCurrentState()) && pendingResult == null) {
            pendingResult = controller.getTestResult();
            btnPhenomenon.setEnabled(true);
            btnExportExcel.setEnabled(true);
            btnExportPdf.setEnabled(true);
            JOptionPane.showMessageDialog(this,
                "试验记录完成！\n总时长: " + pendingResult.totalTestTime + " 秒\n" +
                "炉温1温升: " + String.format("%.1f", pendingResult.deltaTf1) + " °C\n" +
                "样品温升: " + String.format("%.1f", pendingResult.deltaTf) + " °C\n\n" +
                "请点击 [试验记录] 保存试验现象和结果。",
                "试验完成", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ===== 按钮事件 =====
    private void doNewTest() {
        NewTestDialog dialog = new NewTestDialog(this);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            controller.addMessage("新建试验: " + dialog.getProductId() + " / " + dialog.getTestId());
            AppContext.getInstance().setCurrentProductId(dialog.getProductId());
            AppContext.getInstance().setCurrentTestId(dialog.getTestId());
            pendingResult = null;
            lblProductId.setText("样品: " + dialog.getProductId());
            updateButtonStates();
        }
    }

    private void doStartHeat() {
        if (AppContext.getInstance().getCurrentTestId() == null) {
            JOptionPane.showMessageDialog(this, "请先新建试验", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (controller.startHeating()) {
            // 清空图表，从零开始绘制
            seriesTf1.clear();
            seriesTf2.clear();
            seriesTs.clear();
            seriesTc.clear();
            plotTimeCounter = 0;
            updateButtonStates();
        }
    }

    private void doStopHeat() {
        if (controller.stopHeating()) {
            daqWorker.getSimulator().reset();
            updateButtonStates();
        }
    }

    private void doStartRecord() {
        if (controller.startRecording()) {
            controller.recordStartTemperatures(daqWorker.getSimulator());
            updateButtonStates();
        }
    }

    private void doStopRecord() {
        if (controller.stopRecording()) updateButtonStates();
    }

    private void doPhenomenon() {
        if (pendingResult == null && "Complete".equals(controller.getCurrentState())) {
            pendingResult = controller.getTestResult();
        }
        if (pendingResult == null) {
            JOptionPane.showMessageDialog(this, "没有可保存的试验结果", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        PhenomenonDialog dialog = new PhenomenonDialog(this, pendingResult);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            saveTestResult(dialog);
        }
    }

    private void saveTestResult(PhenomenonDialog dialog) {
        try {
            DbHelper db = AppContext.getInstance().getDb();
            String productId = AppContext.getInstance().getCurrentProductId();
            String testId = AppContext.getInstance().getCurrentTestId();

            if (productId == null || testId == null) {
                JOptionPane.showMessageDialog(this, "试验信息不完整", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            TestMaster test = db.getTest(productId, testId);
            double preWeight = test != null ? test.getPreWeight() : 0;
            double postWeight = dialog.getPostWeight();
            double lostWeight = preWeight - postWeight;
            double lostPer = preWeight > 0 ? lostWeight / preWeight * 100 : 0;

            // 保存 CSV
            AppContext.getInstance().getExportService().exportCsv(productId, testId, pendingResult.temperatureLog);

            // 更新数据库
            TestMaster updated = new TestMaster();
            updated.setProductId(productId);
            updated.setTestId(testId);
            updated.setPostWeight(postWeight);
            updated.setLostWeight(lostWeight);
            updated.setLostWeightPer(lostPer);
            updated.setDeltaTf(pendingResult.deltaTf);
            updated.setTotalTestTime(pendingResult.totalTestTime);
            updated.setPhenoCode(dialog.getPhenoCode());
            updated.setFlameTime(dialog.getFlameTime());
            updated.setFlameDuration(dialog.getFlameDuration());
            updated.setMaxTf1(pendingResult.maxTf1); updated.setMaxTf2(pendingResult.maxTf2);
            updated.setMaxTs(pendingResult.maxTs); updated.setMaxTc(pendingResult.maxTc);
            updated.setMaxTf1Time(pendingResult.maxTf1Time); updated.setMaxTf2Time(pendingResult.maxTf2Time);
            updated.setMaxTsTime(pendingResult.maxTsTime); updated.setMaxTcTime(pendingResult.maxTcTime);
            updated.setFinalTf1(pendingResult.finalTf1); updated.setFinalTf2(pendingResult.finalTf2);
            updated.setFinalTs(pendingResult.finalTs); updated.setFinalTc(pendingResult.finalTc);
            updated.setFinalTf1Time(pendingResult.finalTf1Time); updated.setFinalTf2Time(pendingResult.finalTf2Time);
            updated.setFinalTsTime(pendingResult.finalTsTime); updated.setFinalTcTime(pendingResult.finalTcTime);
            updated.setDeltaTf1(pendingResult.deltaTf1); updated.setDeltaTf2(pendingResult.deltaTf2);
            updated.setDeltaTs(pendingResult.deltaTs); updated.setDeltaTc(pendingResult.deltaTc);
            updated.setMemo(dialog.getMemo());
            db.updateTestResult(updated);

            controller.addMessage("试验记录保存成功");

            // 生成 Excel 和 PDF
            TestMaster savedTest = db.getTest(productId, testId);
            if (savedTest != null) {
                try {
                    String excelPath = AppContext.getInstance().getExportService().exportExcel(savedTest, pendingResult.temperatureLog);
                    controller.addMessage("Excel 报告已保存: " + excelPath);
                } catch (Exception e) {
                    controller.addMessage("Excel 报告生成失败: " + e.getMessage());
                }
                try {
                    String pdfPath = AppContext.getInstance().getExportService().exportPdf(savedTest, pendingResult.temperatureLog);
                    controller.addMessage("PDF 报告已保存: " + pdfPath);
                } catch (Exception e) {
                    controller.addMessage("PDF 报告生成失败: " + e.getMessage());
                }
            }

            pendingResult = null;
            controller.completeAndReset();
            AppContext.getInstance().setCurrentProductId(null);
            AppContext.getInstance().setCurrentTestId(null);
            lblProductId.setText("样品: —");
            updateButtonStates();

            JOptionPane.showMessageDialog(this, "试验记录保存成功，报告已生成", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void doExportExcel() {
        try {
            String productId = AppContext.getInstance().getCurrentProductId();
            String testId = AppContext.getInstance().getCurrentTestId();
            if (productId == null || testId == null) {
                JOptionPane.showMessageDialog(this, "没有可导出的试验数据", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            TestMaster test = AppContext.getInstance().getDb().getTest(productId, testId);
            if (test == null) {
                JOptionPane.showMessageDialog(this, "没有可导出的试验数据", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            List<SensorDataPoint> data = pendingResult != null ? pendingResult.temperatureLog : loadCsvData(productId, testId);
            String path = AppContext.getInstance().getExportService().exportExcel(test, data);
            JOptionPane.showMessageDialog(this, "Excel 报告已导出: " + path, "导出成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "导出失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doExportPdf() {
        try {
            String productId = AppContext.getInstance().getCurrentProductId();
            String testId = AppContext.getInstance().getCurrentTestId();
            if (productId == null || testId == null) {
                JOptionPane.showMessageDialog(this, "没有可导出的试验数据", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            TestMaster test = AppContext.getInstance().getDb().getTest(productId, testId);
            if (test == null) {
                JOptionPane.showMessageDialog(this, "没有可导出的试验数据", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            List<SensorDataPoint> data = pendingResult != null ? pendingResult.temperatureLog : loadCsvData(productId, testId);
            String path = AppContext.getInstance().getExportService().exportPdf(test, data);
            JOptionPane.showMessageDialog(this, "PDF 报告已导出: " + path, "导出成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "导出失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<SensorDataPoint> loadCsvData(String productId, String testId) {
        List<SensorDataPoint> result = new ArrayList<>();
        String baseDir = AppContext.getInstance().getConfig("fileStorage.baseDirectory", "./ISO11820");
        Path csvPath = Paths.get(baseDir, "TestData", productId, testId, "sensor_data.csv");

        if (!Files.exists(csvPath)) return result;
        try {
            List<String> lines = Files.readAllLines(csvPath);
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",");
                if (parts.length >= 6) {
                    SensorDataPoint p = new SensorDataPoint();
                    p.time = Integer.parseInt(parts[0]);
                    p.temp1 = Double.parseDouble(parts[1]);
                    p.temp2 = Double.parseDouble(parts[2]);
                    p.tempSurface = Double.parseDouble(parts[3]);
                    p.tempCenter = Double.parseDouble(parts[4]);
                    p.tempCalibration = Double.parseDouble(parts[5]);
                    result.add(p);
                }
            }
        } catch (Exception ignored) {}
        return result;
    }

    // ===== 历史查询 =====
    private void doQuery() {
        try {
            DbHelper db = AppContext.getInstance().getDb();
            LocalDate from = ((java.util.Date) spnFromDate.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate to = ((java.util.Date) spnToDate.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            String operator = cboQueryOperator.getSelectedIndex() > 0 ? (String) cboQueryOperator.getSelectedItem() : null;
            List<TestMaster> tests = db.queryTests(from, to, txtQueryProductId.getText().trim(), operator);

            historyModel.setRowCount(0);
            for (TestMaster t : tests) {
                String status = "10000000".equals(t.getFlag()) ? "已完成" : "未完成";
                historyModel.addRow(new Object[]{
                    t.getTestId(), t.getProductId(), t.getTestDate().toString(),
                    t.getOperatorName(), String.format("%.2f", t.getLostWeightPer()),
                    String.format("%.2f", t.getDeltaTf()), t.getTotalTestTime(), status
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "查询失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTestDetail() {
        int row = tblHistory.getSelectedRow();
        if (row < 0) return;
        String testId = (String) historyModel.getValueAt(row, 0);
        String productId = (String) historyModel.getValueAt(row, 1);

        TestMaster test = AppContext.getInstance().getDb().getTest(productId, testId);
        if (test == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("试验ID: ").append(test.getTestId()).append("\n");
        sb.append("样品编号: ").append(test.getProductId()).append("\n");
        sb.append("试验日期: ").append(test.getTestDate()).append("\n");
        sb.append("操作员: ").append(test.getOperatorName()).append("\n");
        sb.append("设备: ").append(test.getApparatusName()).append("\n");
        sb.append("环境温度: ").append(String.format("%.1f °C", test.getAmbTemp())).append("\n");
        sb.append("环境湿度: ").append(String.format("%.1f %%", test.getAmbHumi())).append("\n");
        sb.append("试验前质量: ").append(String.format("%.2f g", test.getPreWeight())).append("\n");
        sb.append("试验后质量: ").append(String.format("%.2f g", test.getPostWeight())).append("\n");
        sb.append("失重率: ").append(String.format("%.2f %%", test.getLostWeightPer())).append("\n");
        sb.append("样品温升: ").append(String.format("%.2f °C", test.getDeltaTf())).append("\n");
        sb.append("总试验时长: ").append(test.getTotalTestTime()).append(" 秒\n");
        if (test.getFlameDuration() > 0) sb.append("火焰持续时间: ").append(test.getFlameDuration()).append(" 秒\n");
        if (test.getMemo() != null && !test.getMemo().isEmpty()) sb.append("备注: ").append(test.getMemo());

        JOptionPane.showMessageDialog(this, sb.toString(), "试验详情", JOptionPane.INFORMATION_MESSAGE);
    }

    private void doQueryExport() {
        if (historyModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "没有可导出的数据", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("试验记录_" + LocalDate.now() + ".xlsx"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                // 简单 CSV 导出
                StringBuilder sb = new StringBuilder();
                for (int c = 0; c < historyModel.getColumnCount(); c++) {
                    sb.append(historyModel.getColumnName(c)).append(c < historyModel.getColumnCount() - 1 ? "," : "\n");
                }
                for (int r = 0; r < historyModel.getRowCount(); r++) {
                    for (int c = 0; c < historyModel.getColumnCount(); c++) {
                        sb.append(historyModel.getValueAt(r, c)).append(c < historyModel.getColumnCount() - 1 ? "," : "\n");
                    }
                }
                Files.writeString(chooser.getSelectedFile().toPath().getParent().resolve(
                    chooser.getSelectedFile().getName().replace(".xlsx", ".csv")),
                    sb.toString(), java.nio.charset.StandardCharsets.UTF_8);
                JOptionPane.showMessageDialog(this, "导出成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "导出失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== 校准 =====
    private void doCalRecord() {
        try {
            CalibrationRecord record = new CalibrationRecord();
            record.setApparatusId(0);
            record.setOperatorName(AppContext.getInstance().getCurrentUsername());
            record.setCalibrationType("Surface");
            record.setTemperatureData("[" + daqWorker.getSimulator().getTCal() + "]");
            record.setPassedCriteria(1);
            record.setRemarks("手动记录");
            record.setAverageTemperature(daqWorker.getSimulator().getTCal());

            AppContext.getInstance().getDb().insertCalibration(record);
            controller.addMessage("校准数据已记录");
            JOptionPane.showMessageDialog(this, "校准数据已保存", "提示", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "记录失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCalHistory() {
        try {
            List<CalibrationRecord> records = AppContext.getInstance().getDb().getCalibrationHistory();
            calModel.setRowCount(0);
            for (CalibrationRecord r : records) {
                calModel.addRow(new Object[]{
                    r.getId().substring(0, 8),
                    r.getCalibrationDate().length() > 19 ? r.getCalibrationDate().substring(0, 19) : r.getCalibrationDate(),
                    r.getCalibrationType(),
                    r.getOperatorName(),
                    r.getAverageTemperature() != null ? String.format("%.1f", r.getAverageTemperature()) : "",
                    r.getPassedCriteria() == 1 ? "通过" : "未通过",
                    r.getRemarks()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}