package com.example.demo;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MultiTableExcelExporter {

    @Test
    public void poiExport() {
        // 模拟多次查询（每组包含A、B、C三张表的数据）
        List<QueryResult> queryResults = new ArrayList<>();

        // 第一次查询的结果
        queryResults.add(new QueryResult(
                createTableAData1(),  // A表数据
                createTableBData1(),  // B表数据
                createTableCData1()   // C表数据
        ));

        // 第二次查询的结果
        queryResults.add(new QueryResult(
                createTableAData2(),  // D = A表第二次查询
                createTableBData2(),  // E = B表第二次查询
                createTableCData2()   // F = C表第二次查询
        ));

        // 第三次查询的结果
        queryResults.add(new QueryResult(
                createTableAData3(),
                createTableBData3(),
                createTableCData3()
        ));

        // 导出
        exportMultipleQueries(queryResults, "D:/多组查询导出.xlsx");
    }

    /**
     * 封装一次查询的三表结果
     */
    static class QueryResult {
        List<List<String>> tableA; // 对应列 A~D
        List<List<String>> tableB; // 对应列 F~I
        List<List<String>> tableC; // 对应列 K~N
        String queryName; // 查询名称

        public QueryResult(List<List<String>> tableA, List<List<String>> tableB, List<List<String>> tableC) {
            this.tableA = tableA;
            this.tableB = tableB;
            this.tableC = tableC;
        }
    }

    /**
     * 导出多组查询结果到Excel
     */
    public void exportMultipleQueries(List<QueryResult> queryResults, String outputPath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("多组查询汇总");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle groupTitleStyle = createGroupTitleStyle(workbook);

            int currentRow = 0; // 当前行号，纵向累加

            for (int groupIndex = 0; groupIndex < queryResults.size(); groupIndex++) {
                QueryResult group = queryResults.get(groupIndex);

                // 每组之间添加空行分隔（第一组不需要）
                if (groupIndex > 0) {
                    currentRow++; // 空一行
                }

                // 写入该组的标题（合并单元格标识这一组）
                String groupTitle = "第" + (groupIndex + 1) + "次查询结果";
                Row groupTitleRow = sheet.createRow(currentRow++);
                Cell groupTitleCell = groupTitleRow.createCell(0);
                groupTitleCell.setCellValue(groupTitle);
                groupTitleCell.setCellStyle(groupTitleStyle);
                // 合并标题行（跨所有列）
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(
                        currentRow - 1, currentRow - 1, 0, 13));

                // 计算这组中三张表各自的数据行数（不含表头）
                int aRows = group.tableA.size() - 1;
                int bRows = group.tableB.size() - 1;
                int cRows = group.tableC.size() - 1;
                int maxRows = Math.max(aRows, Math.max(bRows, cRows));

                // 记录这组数据的起始行
                int groupStartRow = currentRow;

                // ========== 写入A表（列偏移0，即A~D列）==========
                writeTable(sheet, groupStartRow, "A表-员工信息", group.tableA, 4, maxRows, 0, headerStyle, dataStyle);

                // ========== 写入B表（列偏移5，即F~I列）==========
                writeTable(sheet, groupStartRow, "B表-部门信息", group.tableB, 4, maxRows, 5, headerStyle, dataStyle);

                // ========== 写入C表（列偏移10，即K~N列）==========
                writeTable(sheet, groupStartRow, "C表-项目信息", group.tableC, 4, maxRows, 10, headerStyle, dataStyle);

                // 累加行号：标题 + 三表的表名标题行 + 表头行 + 最大数据行数
                currentRow = groupStartRow + 2 + maxRows;
            }

            // 自动调整列宽
            for (int i = 0; i < 14; i++) {
                sheet.autoSizeColumn(i);
            }

            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(outputPath)) {
                workbook.write(fos);
            }

            System.out.println("导出成功！文件路径：" + outputPath);
            System.out.println("共导出 " + queryResults.size() + " 组查询结果");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 写入单张表（在指定的行和列位置）
     */
    private void writeTable(Sheet sheet, int baseRow, String title,
                            List<List<String>> data, int colCount,
                            int maxRows, int startCol,
                            CellStyle headerStyle, CellStyle dataStyle) {

        // 1. 写表名标题（baseRow行）
        Row titleRow = sheet.getRow(baseRow);
        if (titleRow == null) {
            titleRow = sheet.createRow(baseRow);
        }
        Cell titleCell = titleRow.createCell(startCol);
        titleCell.setCellValue(title);
        titleCell.setCellStyle(headerStyle);

        // 2. 写表头（baseRow + 1行）
        int headerRowNum = baseRow + 1;
        Row headerRow = sheet.getRow(headerRowNum);
        if (headerRow == null) {
            headerRow = sheet.createRow(headerRowNum);
        }
        List<String> headers = data.get(0);
        for (int i = 0; i < colCount; i++) {
            Cell cell = headerRow.createCell(startCol + i);
            cell.setCellValue(headers.get(i));
            cell.setCellStyle(headerStyle);
        }

        // 3. 写数据行，从baseRow + 2开始
        int dataRowNum = baseRow + 2;
        for (int i = 1; i < data.size(); i++) {
            Row dataRow = sheet.getRow(dataRowNum);
            if (dataRow == null) {
                dataRow = sheet.createRow(dataRowNum);
            }
            List<String> rowData = data.get(i);
            for (int j = 0; j < colCount; j++) {
                Cell cell = dataRow.createCell(startCol + j);
                cell.setCellValue(rowData.get(j));
                cell.setCellStyle(dataStyle);
            }
            dataRowNum++;
        }

        // 4. 不足最大行数的部分，补空行
        int actualDataRows = data.size() - 1;
        if (actualDataRows < maxRows) {
            for (int i = actualDataRows; i < maxRows; i++) {
                Row emptyRow = sheet.getRow(dataRowNum);
                if (emptyRow == null) {
                    emptyRow = sheet.createRow(dataRowNum);
                }
                for (int j = 0; j < colCount; j++) {
                    Cell cell = emptyRow.createCell(startCol + j);
                    cell.setCellStyle(dataStyle);
                }
                dataRowNum++;
            }
        }
    }

    // ========== 假数据：多次查询的结果 ==========

    /** 第一次查询 - A表（3条） */
    private List<List<String>> createTableAData1() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("员工ID", "姓名", "年龄", "入职日期"));
        data.add(Arrays.asList("E001", "张三", "28", "2020-03-15"));
        data.add(Arrays.asList("E002", "李四", "32", "2019-07-22"));
        data.add(Arrays.asList("E003", "王五", "25", "2022-01-10"));
        return data;
    }

    /** 第一次查询 - B表（5条） */
    private List<List<String>> createTableBData1() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("部门ID", "部门名称", "负责人", "人数"));
        data.add(Arrays.asList("D001", "技术部", "赵六", "20"));
        data.add(Arrays.asList("D002", "市场部", "钱七", "15"));
        data.add(Arrays.asList("D003", "财务部", "孙八", "8"));
        data.add(Arrays.asList("D004", "人事部", "周九", "6"));
        data.add(Arrays.asList("D005", "运营部", "吴十", "12"));
        return data;
    }

    /** 第一次查询 - C表（2条） */
    private List<List<String>> createTableCData1() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("项目ID", "项目名称", "预算(万)", "状态"));
        data.add(Arrays.asList("P001", "OA系统升级", "50", "进行中"));
        data.add(Arrays.asList("P002", "移动端开发", "80", "规划中"));
        return data;
    }

    /** 第二次查询 - A表（4条） */
    private List<List<String>> createTableAData2() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("员工ID", "姓名", "年龄", "入职日期"));
        data.add(Arrays.asList("E004", "小明", "26", "2021-05-20"));
        data.add(Arrays.asList("E005", "小红", "30", "2018-11-08"));
        data.add(Arrays.asList("E006", "小刚", "29", "2020-09-15"));
        data.add(Arrays.asList("E007", "小丽", "24", "2023-02-28"));
        return data;
    }

    /** 第二次查询 - B表（3条） */
    private List<List<String>> createTableBData2() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("部门ID", "部门名称", "负责人", "人数"));
        data.add(Arrays.asList("D006", "产品部", "郑十一", "10"));
        data.add(Arrays.asList("D007", "设计部", "王十二", "7"));
        data.add(Arrays.asList("D008", "测试部", "李十三", "12"));
        return data;
    }

    /** 第二次查询 - C表（6条） */
    private List<List<String>> createTableCData2() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("项目ID", "项目名称", "预算(万)", "状态"));
        data.add(Arrays.asList("P003", "数据中台", "120", "进行中"));
        data.add(Arrays.asList("P004", "用户画像", "60", "已完成"));
        data.add(Arrays.asList("P005", "推荐系统", "90", "规划中"));
        data.add(Arrays.asList("P006", "风控平台", "150", "进行中"));
        data.add(Arrays.asList("P007", "报表系统", "45", "已完成"));
        data.add(Arrays.asList("P008", "消息推送", "35", "已暂停"));
        return data;
    }

    /** 第三次查询 - A表（2条） */
    private List<List<String>> createTableAData3() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("员工ID", "姓名", "年龄", "入职日期"));
        data.add(Arrays.asList("E008", "大明", "35", "2015-06-01"));
        data.add(Arrays.asList("E009", "二明", "28", "2019-12-12"));
        return data;
    }

    /** 第三次查询 - B表（4条） */
    private List<List<String>> createTableBData3() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("部门ID", "部门名称", "负责人", "人数"));
        data.add(Arrays.asList("D009", "运维部", "张十四", "15"));
        data.add(Arrays.asList("D010", "法务部", "李十五", "5"));
        data.add(Arrays.asList("D011", "行政部", "王十六", "8"));
        data.add(Arrays.asList("D012", "采购部", "赵十七", "6"));
        return data;
    }

    /** 第三次查询 - C表（4条） */
    private List<List<String>> createTableCData3() {
        List<List<String>> data = new ArrayList<>();
        data.add(Arrays.asList("项目ID", "项目名称", "预算(万)", "状态"));
        data.add(Arrays.asList("P009", "云迁移", "200", "规划中"));
        data.add(Arrays.asList("P010", "安全加固", "75", "进行中"));
        data.add(Arrays.asList("P011", "容器化改造", "110", "已完成"));
        data.add(Arrays.asList("P012", "灾备建设", "180", "进行中"));
        return data;
    }

    // ========== 样式 ==========

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    /** 组标题样式 */
    private CellStyle createGroupTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        font.setColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}