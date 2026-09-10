package com.example.demo.util;

import com.example.demo.dto.Student;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.core.io.ClassPathResource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URL;
import java.util.List;

public class StudentExcelExport {

    public static Workbook export(List<Student> students) throws Exception {

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("学生信息");

        // 设置列宽
        sheet.setColumnWidth(0, 18 * 256);
        sheet.setColumnWidth(1, 12 * 256);
        sheet.setColumnWidth(2, 8 * 256);
        sheet.setColumnWidth(3, 8 * 256);
        sheet.setColumnWidth(4, 15 * 256);
        sheet.setColumnWidth(5, 18 * 256);
        sheet.setColumnWidth(6, 30 * 256);
        sheet.setColumnWidth(7, 15 * 256);

        // 表头
        String[] headers = {"学号", "姓名", "性别", "年龄", "班级", "电话", "地址", "学生照片"};

        Row headerRow = sheet.createRow(0);

        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        XSSFDrawing drawing = sheet.createDrawingPatriarch();

        for (int i = 0; i < students.size(); i++) {

            Student s = students.get(i);

            Row row = sheet.createRow(i + 1);
            // row.setHeightInPoints(20); // 行高

            row.createCell(0).setCellValue(s.getStudentId());
            row.createCell(1).setCellValue(s.getName());
            row.createCell(2).setCellValue(s.getGender());
            row.createCell(3).setCellValue(s.getAge());
            row.createCell(4).setCellValue(s.getClassName());
            row.createCell(5).setCellValue(s.getPhone());
            row.createCell(6).setCellValue(s.getAddress());

            // 插入图片
            if (s.getPhotoUrl() != null) {

                String path = "static/images/" + s.getPhotoUrl();

                ClassPathResource resource = new ClassPathResource(path);
                InputStream inputStream = resource.getInputStream();

                byte[] bytes = IOUtils.toByteArray(inputStream);

                int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_JPEG);

                XSSFClientAnchor anchor = new XSSFClientAnchor();

                anchor.setCol1(7);
                anchor.setRow1(i + 1);

                // 图片在单元格内偏移
                anchor.setDx1(Units.pixelToEMU(5));
                anchor.setDy1(Units.pixelToEMU(2));

                XSSFPicture picture = drawing.createPicture(anchor, pictureIdx);

                BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(bytes));

                int imgWidth = image.getWidth();
                int imgHeight = image.getHeight();

                // 按行高和列宽计算缩放比例
                float cellWidth = sheet.getColumnWidth(7) / 256f * 7;
                float cellHeight = row.getHeightInPoints();

                float scaleX = cellWidth / imgWidth;
                float scaleY = cellHeight / imgHeight;
                float scale = Math.min(scaleX, scaleY);

                picture.resize(scale);
            }
        }

        return workbook;
    }

    public static HSSFWorkbook export2(List<Student> students) throws Exception {

        HSSFWorkbook workbook = new HSSFWorkbook();
        HSSFSheet sheet = workbook.createSheet("学生信息");

        // 设置列宽
        sheet.setColumnWidth(0, 18 * 256);
        sheet.setColumnWidth(1, 12 * 256);
        sheet.setColumnWidth(2, 8 * 256);
        sheet.setColumnWidth(3, 8 * 256);
        sheet.setColumnWidth(4, 15 * 256);
        sheet.setColumnWidth(5, 18 * 256);
        sheet.setColumnWidth(6, 30 * 256);
        sheet.setColumnWidth(7, 25 * 256); // 图片列

        // 表头
        String[] headers = {"学号", "姓名", "性别", "年龄", "班级", "电话", "地址", "学生照片"};

        HSSFRow headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(30);

        HSSFCellStyle headerStyle = workbook.createCellStyle();
        HSSFFont font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        for (int i = 0; i < headers.length; i++) {
            HSSFCell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 画图管理器（一个 Sheet 只需要一个）
        HSSFPatriarch drawing = sheet.createDrawingPatriarch();
        for (int i = 0; i < students.size(); i++) {

            Student s = students.get(i);
            int rowIdx = i + 1;
            HSSFRow row = sheet.createRow(rowIdx);
            // row.setHeightInPoints(30);

            row.createCell(0).setCellValue(s.getStudentId());
            row.createCell(1).setCellValue(s.getName());
            row.createCell(2).setCellValue(s.getGender());
            row.createCell(3).setCellValue(s.getAge());
            row.createCell(4).setCellValue(s.getClassName());
            row.createCell(5).setCellValue(s.getPhone());
            row.createCell(6).setCellValue(s.getAddress());

            // 插入图片
            // 在循环内部插入图片的部分
            if (s.getPhotoUrl() != null) {
                try {
                    String path = "static/images/" + s.getPhotoUrl();
                    ClassPathResource resource = new ClassPathResource(path);
                    byte[] bytes = IOUtils.toByteArray(resource.getInputStream());

                    // 获取图片的原始宽高
                    BufferedImage img = ImageIO.read(new java.io.ByteArrayInputStream(bytes));
                    double imgWidth = img.getWidth();
                    double imgHeight = img.getHeight();
                    double imgRatio = imgWidth / imgHeight; // 图片的宽高比

                    // 假设单元格目前的视觉宽高比（需要根据你设置的 ColumnWidth 和 RowHeight 估算）
                    // HSSF 1个单位列宽约等于 8 像素，1个单位行高约等于 1.3 像素
                    double cellWidthPx = sheet.getColumnWidth(7) / 256.0 * 8.0;
                    double cellHeightPx = row.getHeightInPoints() * 1.33;
                    double cellRatio = cellWidthPx / cellHeightPx;

                    int dx1 = 0, dy1 = 0, dx2 = 1023, dy2 = 255;

                    if (imgRatio > cellRatio) {
                        // 图片太宽了，上下留白（调整 dy）
                        double targetHeight = 255 * (cellRatio / imgRatio);
                        dy1 = (int) ((255 - targetHeight) / 2);
                        dy2 = (int) (dy1 + targetHeight);
                    } else {
                        // 图片太高了，左右留白（调整 dx）
                        double targetWidth = 1023 * (imgRatio / cellRatio);
                        dx1 = (int) ((1023 - targetWidth) / 2);
                        dx2 = (int) (dx1 + targetWidth);
                    }

                    int pictureIdx = workbook.addPicture(bytes, HSSFWorkbook.PICTURE_TYPE_JPEG);
                    HSSFClientAnchor anchor = new HSSFClientAnchor(
                            dx1, dy1, dx2, dy2,
                            (short) 7, rowIdx, (short) 7, rowIdx
                    );
                    anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                    drawing.createPicture(anchor, pictureIdx);

                } catch (Exception e) {
                    row.createCell(7).setCellValue("图片加载失败");
                }
            }
            // if (s.getPhotoUrl() != null) {
            //     String path = "static/images/" + s.getPhotoUrl();
            //     ClassPathResource resource = new ClassPathResource(path);
            //
            //     byte[] bytes;
            //     try (InputStream is = resource.getInputStream()) {
            //         bytes = IOUtils.toByteArray(is);
            //     }
            //
            //     int pictureIdx = workbook.addPicture(bytes, HSSFWorkbook.PICTURE_TYPE_JPEG);
            //
            //     // 【最稳妥的打法】手动指定 dx/dy，不调用容易报错的 resize()
            //     // 参数含义：dx1, dy1, dx2, dy2, col1, row1, col2, row2
            //     // dx: 0-1023, dy: 0-255
            //     HSSFClientAnchor anchor = new HSSFClientAnchor(
            //             100,  // dx1: 左边距（约单元格宽度的 10%）
            //             10,   // dy1: 上边距
            //             924,  // dx2: 右边点（1024 - 100，即留出右边距）
            //             245,  // dy2: 下边点（256 - 10，即留出下边距）
            //             (short) 7, rowIdx, // 起始单元格（第 7 列，当前行）
            //             (short) 7, rowIdx  // 结束单元格（同上，限制在单个单元格内）
            //     );
            //
            //     anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
            //     drawing.createPicture(anchor, pictureIdx);
            //
            //     // 3. 【核心】让图片根据单元格自适应
            //     // resize(1.0) 表示按原始比例缩放，resize(0.8) 表示占单元格 80%
            //     // 如果想让图片自动居中且不超出，可以使用下面的微调方法
            //     // picture.resize(0.8);
            // }
        }

        return workbook;
    }

    public static HSSFWorkbook export3(List<Student> students) throws Exception {

        HSSFWorkbook workbook = new HSSFWorkbook();
        HSSFSheet sheet = workbook.createSheet("学生信息");

        // 1. 设置列宽 (单位：1/256字符宽度)
        sheet.setColumnWidth(0, 15 * 256);
        sheet.setColumnWidth(1, 12 * 256);
        sheet.setColumnWidth(2, 8 * 256);
        sheet.setColumnWidth(3, 8 * 256);
        sheet.setColumnWidth(4, 15 * 256);
        sheet.setColumnWidth(5, 18 * 256);
        sheet.setColumnWidth(6, 30 * 256);
        sheet.setColumnWidth(7, 20 * 256); // 图片列宽

        // 表头样式
        HSSFRow headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(30);

        HSSFCellStyle headerStyle = workbook.createCellStyle();
        HSSFFont font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        String[] headers = {"学号", "姓名", "性别", "年龄", "班级", "电话", "地址", "学生照片"};
        for (int i = 0; i < headers.length; i++) {
            HSSFCell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 画图管理器（一个 Sheet 只需要一个）
        HSSFPatriarch drawing = sheet.createDrawingPatriarch();

        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            int rowIdx = i + 1;
            HSSFRow row = sheet.createRow(rowIdx);

            // 【关键】设置行高，确保能放下图片 (单位：Points)
            // 60-80 Points 比较适合放置头像
            row.setHeightInPoints(80);

            row.createCell(0).setCellValue(s.getStudentId());
            row.createCell(1).setCellValue(s.getName());
            row.createCell(2).setCellValue(s.getGender());
            row.createCell(3).setCellValue(s.getAge());
            row.createCell(4).setCellValue(s.getClassName());
            row.createCell(5).setCellValue(s.getPhone());
            row.createCell(6).setCellValue(s.getAddress());

            // 插入图片
            if (s.getPhotoUrl() != null) {
                try {
                    String path = "static/images/" + s.getPhotoUrl();
                    ClassPathResource resource = new ClassPathResource(path);

                    byte[] bytes;
                    try (InputStream is = resource.getInputStream()) {
                        bytes = IOUtils.toByteArray(is);
                    }

                    int pictureIdx = workbook.addPicture(bytes, HSSFWorkbook.PICTURE_TYPE_JPEG);

                    // 创建锚点：定位到第 7 列，第 rowIdx 行
                    // 参数：dx1, dy1, dx2, dy2 (边距偏移), col1, row1, col2, row2
                    // HSSF 的 dx 范围 0-1023, dy 范围 0-255
                    HSSFClientAnchor anchor = new HSSFClientAnchor(
                            20, 10, 0, 0, // 左上角稍微留点边距
                            (short) 7, rowIdx, (short) 7, rowIdx
                    );
                    anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    HSSFPicture picture = drawing.createPicture(anchor, pictureIdx);

                    // 【核心改进】使用 resize() 自动调整比例
                    // 1.0 代表原始大小。如果想让图片自适应单元格且不变形：
                    // 先调用一次无参 resize()，它会恢复原图比例，再根据需要手动微调
                    picture.resize(0.9); // 缩放到单元格的 90% 大小，避免压线

                } catch (Exception e) {
                    // 防止单张图片加载失败导致整个导出崩溃
                    row.createCell(7).setCellValue("图片加载失败");
                }
            }
        }

        return workbook;
    }
}