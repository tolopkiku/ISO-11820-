package com.iso11820.services;

import com.iso11820.models.TestMaster;
import com.iso11820.services.TestController.SensorDataPoint;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 导出服务 —— CSV / Excel / PDF
 */
public class ExportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public String exportCsv(String productId, String testId, List<SensorDataPoint> data) throws IOException {
        String baseDir = AppContext.getInstance().getConfig("fileStorage.baseDirectory", "./ISO11820");
        Path dir = Paths.get(baseDir, "TestData", productId, testId);
        Files.createDirectories(dir);
        Path filePath = dir.resolve("sensor_data.csv");

        StringBuilder sb = new StringBuilder("Time,Temp1,Temp2,TempSurface,TempCenter,TempCalibration\n");
        for (SensorDataPoint p : data) {
            sb.append(String.format("%d,%.1f,%.1f,%.1f,%.1f,%.1f\n",
                p.time, p.temp1, p.temp2, p.tempSurface, p.tempCenter, p.tempCalibration));
        }
        Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8);
        return filePath.toString();
    }

    public String exportExcel(TestMaster test, List<SensorDataPoint> data) throws IOException {
        String baseDir = AppContext.getInstance().getConfig("report.outputDirectory", "D:/ISO11820/Reports");
        Files.createDirectories(Paths.get(baseDir));
        String filePath = Paths.get(baseDir, test.getTestId() + "_报告.xlsx").toString();

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            // Sheet1: 试验信息
            XSSFSheet sheet1 = wb.createSheet("试验信息");
            XSSFCellStyle headerStyle = wb.createCellStyle();
            XSSFFont headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 16);
            headerStyle.setFont(headerFont);

            Row titleRow = sheet1.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("ISO 11820 建筑材料不燃性试验报告");
            titleCell.setCellStyle(headerStyle);
            sheet1.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));

            XSSFCellStyle boldStyle = wb.createCellStyle();
            XSSFFont boldFont = wb.createFont();
            boldFont.setBold(true);
            boldStyle.setFont(boldFont);

            int row = 2;
            row = addInfoRow(sheet1, row, "样品编号", test.getProductId(), boldStyle);
            row = addInfoRow(sheet1, row, "试验ID", test.getTestId(), boldStyle);
            row = addInfoRow(sheet1, row, "试验日期", test.getTestDate().format(DATE_FMT), boldStyle);
            row = addInfoRow(sheet1, row, "操作员", test.getOperatorName(), boldStyle);
            row = addInfoRow(sheet1, row, "设备名称", test.getApparatusName(), boldStyle);
            row = addInfoRow(sheet1, row, "环境温度", String.format("%.1f °C", test.getAmbTemp()), boldStyle);
            row = addInfoRow(sheet1, row, "环境湿度", String.format("%.1f %%", test.getAmbHumi()), boldStyle);
            row = addInfoRow(sheet1, row, "试验前质量", String.format("%.2f g", test.getPreWeight()), boldStyle);
            row = addInfoRow(sheet1, row, "试验后质量", String.format("%.2f g", test.getPostWeight()), boldStyle);
            row = addInfoRow(sheet1, row, "失重率", String.format("%.2f %%", test.getLostWeightPer()), boldStyle);
            row = addInfoRow(sheet1, row, "样品温升", String.format("%.2f °C", test.getDeltaTf()), boldStyle);
            row = addInfoRow(sheet1, row, "总试验时长", test.getTotalTestTime() + " 秒", boldStyle);
            row = addInfoRow(sheet1, row, "判定结论", getVerdict(test), boldStyle);

            // Sheet2: 温度数据
            XSSFSheet sheet2 = wb.createSheet("温度数据");
            String[] headers = {"时间(秒)", "炉温1(°C)", "炉温2(°C)", "表面温(°C)", "中心温(°C)", "校准温(°C)"};
            Row hRow = sheet2.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                hRow.createCell(i).setCellValue(headers[i]);
            }
            for (int i = 0; i < data.size(); i++) {
                SensorDataPoint p = data.get(i);
                Row r = sheet2.createRow(i + 1);
                r.createCell(0).setCellValue(p.time);
                r.createCell(1).setCellValue(p.temp1);
                r.createCell(2).setCellValue(p.temp2);
                r.createCell(3).setCellValue(p.tempSurface);
                r.createCell(4).setCellValue(p.tempCenter);
                r.createCell(5).setCellValue(p.tempCalibration);
            }

            // Sheet3: 温度曲线图 (使用 JFreeChart 生成图片嵌入)
            XSSFSheet sheet3 = wb.createSheet("温度曲线");
            JFreeChart chart = createChart(data);
            // 保存图表为图片
            Path chartPath = Paths.get(baseDir, test.getTestId() + "_chart.png");
            ChartUtils.saveChartAsPNG(chartPath.toFile(), chart, 800, 500);

            try (FileInputStream fis = new FileInputStream(chartPath.toFile())) {
                byte[] imgBytes = fis.readAllBytes();
                int picIdx = wb.addPicture(imgBytes, Workbook.PICTURE_TYPE_PNG);
                XSSFDrawing drawing = sheet3.createDrawingPatriarch();
                XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, 2, 0, 12, 25);
                drawing.createPicture(anchor, picIdx);
            }
            Files.deleteIfExists(chartPath);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                wb.write(fos);
            }
        }
        return filePath;
    }

    private JFreeChart createChart(List<SensorDataPoint> data) {
        XYSeries s1 = new XYSeries("炉温1");
        XYSeries s2 = new XYSeries("炉温2");
        XYSeries s3 = new XYSeries("表面温");
        XYSeries s4 = new XYSeries("中心温");

        for (SensorDataPoint p : data) {
            s1.add(p.time, p.temp1);
            s2.add(p.time, p.temp2);
            s3.add(p.time, p.tempSurface);
            s4.add(p.time, p.tempCenter);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(s1);
        dataset.addSeries(s2);
        dataset.addSeries(s3);
        dataset.addSeries(s4);

        JFreeChart chart = ChartFactory.createXYLineChart(
            "温度曲线", "时间 (秒)", "温度 (°C)", dataset,
            PlotOrientation.VERTICAL, true, true, false
        );

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(new Color(25, 25, 25));
        plot.setDomainGridlinePaint(Color.GRAY);
        plot.setRangeGridlinePaint(Color.GRAY);

        // Y轴：自动范围 + 刻度单位
        plot.getRangeAxis().setAutoRange(true);
        plot.getRangeAxis().setAutoRangeMinimumSize(50);
        plot.getRangeAxis().setLowerMargin(0.08);
        plot.getRangeAxis().setUpperMargin(0.08);
        ((org.jfree.chart.axis.NumberAxis) plot.getRangeAxis()).setAutoRangeIncludesZero(false);

        // X轴：刻度单位
        ((org.jfree.chart.axis.NumberAxis) plot.getDomainAxis()).setTickUnit(new org.jfree.chart.axis.NumberTickUnit(50));

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, new Color(255, 165, 0));
        renderer.setSeriesPaint(1, new Color(255, 140, 0));
        renderer.setSeriesPaint(2, new Color(0, 255, 255));
        renderer.setSeriesPaint(3, new Color(0, 255, 0));
        for (int i = 0; i < 4; i++) {
            renderer.setSeriesShapesVisible(i, false);
            renderer.setSeriesStroke(i, new BasicStroke(1.5f));
        }
        plot.setRenderer(renderer);

        // 设置中文字体
        Font chartFont = new Font("Microsoft YaHei", Font.PLAIN, 12);
        chart.getTitle().setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        chart.getLegend().setItemFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        plot.getDomainAxis().setLabelFont(chartFont);
        plot.getDomainAxis().setTickLabelFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        plot.getRangeAxis().setLabelFont(chartFont);
        plot.getRangeAxis().setTickLabelFont(new Font("Microsoft YaHei", Font.PLAIN, 10));

        return chart;
    }

    public String exportPdf(TestMaster test, List<SensorDataPoint> data) throws IOException {
        String baseDir = AppContext.getInstance().getConfig("report.outputDirectory", "./ISO11820/Reports");
        Files.createDirectories(Paths.get(baseDir));
        String filePath = Paths.get(baseDir, test.getTestId() + "_报告.pdf").toString();

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            // 加载中文字体
            PDType0Font font = loadChineseFont(document);
            PDType0Font fontBold = font; // 中文 TrueType 字体自带粗体

            try (PDPageContentStream cs = new PDPageContentStream(document, page,
                    PDPageContentStream.AppendMode.OVERWRITE, true, true)) {
                float y = 750;
                float margin = 50;

                // 标题
                cs.beginText();
                cs.setFont(fontBold, 16);
                cs.newLineAtOffset(margin, y);
                cs.showText("ISO 11820 建筑材料不燃性试验报告");
                cs.endText();
                y -= 30;

                // 试验概要
                cs.setFont(font, 11);
                String[] lines = {
                    "样品编号: " + test.getProductId(),
                    "试验ID: " + test.getTestId(),
                    "试验日期: " + test.getTestDate().format(DATE_FMT),
                    "操作员: " + test.getOperatorName(),
                    "设备: " + test.getApparatusName() + " (" + test.getApparatusId() + ")",
                    "环境温度: " + String.format("%.1f °C", test.getAmbTemp()),
                    "环境湿度: " + String.format("%.1f %%", test.getAmbHumi()),
                    "试验前质量: " + String.format("%.2f g", test.getPreWeight()),
                    "试验后质量: " + String.format("%.2f g", test.getPostWeight()),
                    "失重率: " + String.format("%.2f %%", test.getLostWeightPer()),
                    "样品温升: " + String.format("%.2f °C", test.getDeltaTf()),
                    "总试验时长: " + test.getTotalTestTime() + " 秒",
                    "",
                    "判定结论: " + getVerdict(test)
                };

                for (String line : lines) {
                    cs.beginText();
                    cs.newLineAtOffset(margin, y);
                    cs.showText(line);
                    cs.endText();
                    y -= 18;
                }

                if (test.getMemo() != null && !test.getMemo().isEmpty()) {
                    cs.beginText();
                    cs.newLineAtOffset(margin, y);
                    cs.showText("备注: " + test.getMemo());
                    cs.endText();
                }
            }

            document.save(filePath);
        }
        return filePath;
    }

    private PDType0Font loadChineseFont(PDDocument document) throws IOException {
        // 尝试从 Windows 字体目录加载
        String[] fontPaths = {
            "C:/Windows/Fonts/simhei.ttf",
            "C:/Windows/Fonts/simkai.ttf",
            "C:/Windows/Fonts/msyh.ttc",
            "C:/Windows/Fonts/simsun.ttc",
            "C:/Windows/Fonts/msyh.ttf",
            "C:/Windows/Fonts/simsun.ttf",
        };
        for (String path : fontPaths) {
            File fontFile = new File(path);
            if (fontFile.exists()) {
                return PDType0Font.load(document, fontFile);
            }
        }
        throw new IOException("未找到中文字体，请确认系统已安装微软雅黑或宋体");
    }

    private static String getVerdict(TestMaster test) {
        boolean pass = test.getDeltaTf() <= 50 && test.getLostWeightPer() <= 50 && test.getFlameDuration() < 5;
        return pass ? "通过 — 样品符合不燃性要求" : "不通过 — 样品不符合不燃性要求";
    }

    private static int addInfoRow(XSSFSheet sheet, int row, String label, String value, XSSFCellStyle boldStyle) {
        Row r = sheet.createRow(row);
        Cell c0 = r.createCell(0);
        c0.setCellValue(label);
        c0.setCellStyle(boldStyle);
        r.createCell(1).setCellValue(value);
        return row + 1;
    }
}