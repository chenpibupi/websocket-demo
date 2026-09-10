package com.example.demo;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.example.demo.dto.CoolingTowerDTO;
import com.example.demo.dto.CoolingTowerItemDTO;
import com.example.demo.dto.CoolingTowerParamDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.util.*;

/**
 * 冷却塔 Excel 导入测试
 *
 * <pre>
 * Sheet 横向三区块布局:
 *   [区域A: A-D列]  |  [区域B: E-H列]  |  [区域C: I-L列]
 *   系列/型号/类型/水量 | 型号/标配名/参数名/参数值 | 型号/选配名/参数名/参数值
 *
 * 聚合逻辑: 以"型号"为Key, 将区域B/C的子表数据归流到区域A的主对象中
 * </pre>
 *
 * <h3>数据库 DDL (MySQL)</h3>
 * <pre>
 * -- 主表: 冷却塔基本配置
 * CREATE TABLE cooling_tower (
 *     id          BIGINT AUTO_INCREMENT PRIMARY KEY,
 *     series      VARCHAR(100)  COMMENT '系列',
 *     model       VARCHAR(100)  NOT NULL COMMENT '型号(业务主键)',
 *     type        VARCHAR(100)  COMMENT '类型',
 *     water_volume VARCHAR(50)  COMMENT '水量',
 *     created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
 *     updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 *     UNIQUE KEY uk_model (model),
 *     INDEX idx_series (series)
 * ) COMMENT '冷却塔基本配置';
 *
 * -- 标配项子表
 * CREATE TABLE cooling_tower_standard_item (
 *     id          BIGINT AUTO_INCREMENT PRIMARY KEY,
 *     tower_model VARCHAR(100) NOT NULL COMMENT '冷却塔型号(外键)',
 *     item_name   VARCHAR(200) COMMENT '标配部件名称',
 *     param_name  VARCHAR(200) COMMENT '参数名',
 *     param_value VARCHAR(500) COMMENT '参数值',
 *     sort_order  INT DEFAULT 0 COMMENT '排序',
 *     INDEX idx_tower_model (tower_model),
 *     CONSTRAINT fk_std_tower FOREIGN KEY (tower_model)
 *         REFERENCES cooling_tower(model) ON DELETE CASCADE
 * ) COMMENT '冷却塔标配项明细';
 *
 * -- 选配项子表
 * CREATE TABLE cooling_tower_optional_item (
 *     id          BIGINT AUTO_INCREMENT PRIMARY KEY,
 *     tower_model VARCHAR(100) NOT NULL COMMENT '冷却塔型号(外键)',
 *     item_name   VARCHAR(200) COMMENT '选配部件名称',
 *     param_name  VARCHAR(200) COMMENT '参数名',
 *     param_value VARCHAR(500) COMMENT '参数值',
 *     sort_order  INT DEFAULT 0 COMMENT '排序',
 *     INDEX idx_tower_model (tower_model),
 *     CONSTRAINT fk_opt_tower FOREIGN KEY (tower_model)
 *         REFERENCES cooling_tower(model) ON DELETE CASCADE
 * ) COMMENT '冷却塔选配项明细';
 * </pre>
 */
public class CoolingTowerExcelImportTest {

    private static final String TEST_FILE = "D:/冷却塔导入模板"+"112"+".xlsx";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // ============================================================
    // 1. 平坦行映射实体 (Excel 单行 ↔ 12列)
    // ============================================================

    @Data
    public static class CoolingTowerExcelRow {

        // -------- 区域A: 冷却塔基本配置 (A-D列) --------
        @ExcelProperty(index = 0, value = "系列")
        @Excel(name = "系列", orderNum = "0")
        private String series;

        @ExcelProperty(index = 1, value = "型号")
        @Excel(name = "型号", orderNum = "1")
        private String model;

        @ExcelProperty(index = 2, value = "类型")
        @Excel(name = "类型", orderNum = "2")
        private String type;

        @ExcelProperty(index = 3, value = "水量")
        @Excel(name = "水量", orderNum = "3")
        private String waterVolume;

        // -------- 区域B: 标配项明细 (E-H列) --------
        @ExcelProperty(index = 4, value = "标配-型号")
        @Excel(name = "标配-型号", orderNum = "4")
        private String stdTowerModel;

        @ExcelProperty(index = 5, value = "标配-部件名称")
        @Excel(name = "标配-部件名称", orderNum = "5")
        private String stdItemName;

        @ExcelProperty(index = 6, value = "标配-参数名")
        @Excel(name = "标配-参数名", orderNum = "6")
        private String stdParamName;

        @ExcelProperty(index = 7, value = "标配-参数值")
        @Excel(name = "标配-参数值", orderNum = "7")
        private String stdParamValue;

        // -------- 区域C: 选配项明细 (I-L列) --------
        @ExcelProperty(index = 8, value = "选配-型号")
        @Excel(name = "选配-型号", orderNum = "8")
        private String optTowerModel;

        @ExcelProperty(index = 9, value = "选配-部件名称")
        @Excel(name = "选配-部件名称", orderNum = "9")
        private String optItemName;

        @ExcelProperty(index = 10, value = "选配-参数名")
        @Excel(name = "选配-参数名", orderNum = "10")
        private String optParamName;

        @ExcelProperty(index = 11, value = "选配-参数值")
        @Excel(name = "选配-参数值", orderNum = "11")
        private String optParamValue;
    }

    // ============================================================
    // 2. EasyExcel 实现
    // ============================================================

    @Test
    public void testEasyExcelImport() throws Exception {
        System.out.println("========== EasyExcel 导入 ==========");

        // 2.1 生成测试文件
        // generateTestExcel(TEST_FILE);

        // 2.2 使用 EasyExcel ReadListener 逐行读取
        List<CoolingTowerExcelRow> allRows = new ArrayList<>();
        EasyExcel.read(TEST_FILE, CoolingTowerExcelRow.class,
                new ReadListener<CoolingTowerExcelRow>() {
                    @Override
                    public void invoke(CoolingTowerExcelRow row, AnalysisContext context) {
                        allRows.add(row);
                    }

                    @Override
                    public void doAfterAllAnalysed(AnalysisContext context) {
                        System.out.println("EasyExcel 读取完成, 共 " + allRows.size() + " 行");
                    }

                    @Override
                    public void onException(Exception e, AnalysisContext context) {
                        System.err.println("EasyExcel 读取异常: " + e.getMessage());
                    }
                })
                .sheet()
                .headRowNumber(1) // 第1行是表头
                .doRead();

        // 2.3 聚合 + 校验
        List<CoolingTowerDTO> result = aggregate(allRows);
        List<String> errors = validate(allRows, result);

        // 2.4 输出
        printResult(result, errors);
    }

    // ============================================================
    // 3. EasyPOI 实现
    // ============================================================

    @Test
    public void testEasyPoiImport() throws Exception {
        System.out.println("========== EasyPOI 导入 ==========");

        generateTestExcel(TEST_FILE);

        // 3.1 EasyPOI 注解映射导入
        ImportParams params = new ImportParams();
        params.setTitleRows(0);     // 无标题行
        params.setHeadRows(1);      // 第1行为表头
        params.setStartSheetIndex(0);

        List<CoolingTowerExcelRow> allRows =
                ExcelImportUtil.importExcel(
                        new File(TEST_FILE),
                        CoolingTowerExcelRow.class,
                        params);

        System.out.println("EasyPOI 读取完成, 共 " + allRows.size() + " 行");

        // 3.2 聚合 + 校验 (与 EasyExcel 共用同一套聚合逻辑)
        List<CoolingTowerDTO> result = aggregate(allRows);
        List<String> errors = validate(allRows, result);

        // 3.3 输出
        printResult(result, errors);
    }

    // ============================================================
    // 4. 核心聚合逻辑 (库无关)
    // ============================================================

    /**
     * 将平坦行列表聚合为三层嵌套的 CoolingTowerDTO 列表
     *
     * 规则:
     * - 区域A: model 不为空即视为一个独立的冷却塔型号
     * - 区域B/C: towerModel 关联到区域A的 model
     * - 同一部件的多行参数: itemName 只在首行出现, 后续行留空, 需"向下填充"
     */
    private List<CoolingTowerDTO> aggregate(List<CoolingTowerExcelRow> rows) {
        Map<String, CoolingTowerDTO> towerMap = new LinkedHashMap<>();

        // Phase 1: 解析区域A (A-D列)
        for (CoolingTowerExcelRow row : rows) {
            String model = blankToNull(row.getModel());
            if (model != null) {
                CoolingTowerDTO tower = new CoolingTowerDTO();
                tower.setSeries(blankToNull(row.getSeries()));
                tower.setModel(model);
                tower.setType(blankToNull(row.getType()));
                tower.setWaterVolume(blankToNull(row.getWaterVolume()));
                towerMap.put(model, tower);
            }
        }

        // Phase 2: 解析区域B — 标配项 (E-H列), itemName 向下填充
        String currentStdItemName = null;
        for (CoolingTowerExcelRow row : rows) {
            String towerModel = blankToNull(row.getStdTowerModel());
            if (towerModel == null) {
                continue;
            }
            CoolingTowerDTO tower = towerMap.get(towerModel);
            if (tower == null) {
                continue; // 容错: 校验阶段统一报错
            }

            // 向下填充 itemName
            String itemName = blankToNull(row.getStdItemName());
            if (itemName != null) {
                currentStdItemName = itemName;
            }

            if (currentStdItemName == null) {
                continue; // 无部件名则跳过
            }

            String paramName = blankToNull(row.getStdParamName());
            String paramValue = blankToNull(row.getStdParamValue());
            if (paramName == null) {
                continue;
            }

            CoolingTowerItemDTO item = findOrCreateItem(
                    tower.getStandardItems(), towerModel, currentStdItemName);
            CoolingTowerParamDTO param = new CoolingTowerParamDTO();
            param.setParamName(paramName);
            param.setParamValue(paramValue);
            item.getParams().add(param);
        }

        // Phase 3: 解析区域C — 选配项 (I-L列), 同理
        String currentOptItemName = null;
        for (CoolingTowerExcelRow row : rows) {
            String towerModel = blankToNull(row.getOptTowerModel());
            if (towerModel == null) {
                continue;
            }
            CoolingTowerDTO tower = towerMap.get(towerModel);
            if (tower == null) {
                continue;
            }

            String itemName = blankToNull(row.getOptItemName());
            if (itemName != null) {
                currentOptItemName = itemName;
            }

            if (currentOptItemName == null) {
                continue;
            }

            String paramName = blankToNull(row.getOptParamName());
            String paramValue = blankToNull(row.getOptParamValue());
            if (paramName == null) {
                continue;
            }

            CoolingTowerItemDTO item = findOrCreateItem(
                    tower.getOptionalItems(), towerModel, currentOptItemName);
            CoolingTowerParamDTO param = new CoolingTowerParamDTO();
            param.setParamName(paramName);
            param.setParamValue(paramValue);
            item.getParams().add(param);
        }

        return new ArrayList<>(towerMap.values());
    }

    /**
     * 容错校验: 区域B/C中引用的型号在区域A中不存在时报告错误
     */
    private List<String> validate(List<CoolingTowerExcelRow> rows,
                                   List<CoolingTowerDTO> result) {
        List<String> errors = new ArrayList<>();
        Set<String> knownModels = new HashSet<>();
        for (CoolingTowerDTO t : result) {
            knownModels.add(t.getModel());
        }

        int rowNum = 2; // 第1行是表头, 数据从第2行开始
        for (CoolingTowerExcelRow row : rows) {
            String stdModel = blankToNull(row.getStdTowerModel());
            if (stdModel != null && !knownModels.contains(stdModel)) {
                errors.add("第 " + rowNum + " 行标配项对应冷却塔型号 [" + stdModel + "] 在区域A中不存在");
            }

            String optModel = blankToNull(row.getOptTowerModel());
            if (optModel != null && !knownModels.contains(optModel)) {
                errors.add("第 " + rowNum + " 行选配项对应冷却塔型号 [" + optModel + "] 在区域A中不存在");
            }
            rowNum++;
        }

        return errors;
    }

    // ============================================================
    // 5. 辅助方法
    // ============================================================

    /** 在列表中查找或创建指定名称的部件 */
    private CoolingTowerItemDTO findOrCreateItem(List<CoolingTowerItemDTO> items,
                                                  String towerModel,
                                                  String itemName) {
        for (CoolingTowerItemDTO item : items) {
            if (itemName.equals(item.getItemName())) {
                return item;
            }
        }
        CoolingTowerItemDTO newItem = new CoolingTowerItemDTO();
        newItem.setTowerModel(towerModel);
        newItem.setItemName(itemName);
        items.add(newItem);
        return newItem;
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String trimmed = s.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void printResult(List<CoolingTowerDTO> towers, List<String> errors)
            throws Exception {
        System.out.println("\n--- 聚合结果 (JSON) ---");
        System.out.println(MAPPER.writerWithDefaultPrettyPrinter()
                .writeValueAsString(towers));

        if (!errors.isEmpty()) {
            System.out.println("\n--- 校验错误 ---");
            errors.forEach(System.out::println);
        }

        System.out.println("\n解析型号数: " + towers.size());
        for (CoolingTowerDTO t : towers) {
            System.out.printf("  [%s] %s — 标配%d项, 选配%d项%n",
                    t.getModel(), t.getType(),
                    t.getStandardItems().size(),
                    t.getOptionalItems().size());
        }
    }

    // ============================================================
    // 6. 生成测试 Excel
    // ============================================================

    private void generateTestExcel(String filePath) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("冷却塔配置");

        // ---- 表头 ----
        String[] headers = {
                "系列", "型号", "类型", "水量",
                "标配-型号", "标配-部件名称", "标配-参数名", "标配-参数值",
                "选配-型号", "选配-部件名称", "选配-参数名", "选配-参数值"
        };
        CellStyle headerStyle = createHeaderStyle(wb);
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // ---- 数据 ----
        // 型号1: CT-200T (区域A占1行, 区域B占3行(2部件), 区域C占2行(1部件))
        // 型号2: CT-350T (区域A占1行, 区域B占4行(2部件), 区域C占2行(2部件))

        CellStyle dataStyle = createDataStyle(wb);
        int rowIdx = 1;

        // --- 型号 CT-200T ---
        // 行1: 区域A=有值, 区域B=风机/直径, 区域C=消音器/降噪等级
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                "CT-S", "CT-200T", "横流式", "200m³/h",
                "CT-200T", "风机", "直径", "Φ2400mm",
                "CT-200T", "消音器", "降噪等级", "A级");
        // 行2: 区域B=风机/功率(部件名留空), 区域C=消音器/材质
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                null, null, null, null,
                "CT-200T", null, "功率", "7.5kW",
                "CT-200T", null, "材质", "304不锈钢");
        // 行3: 区域B=电机/功率, 区域C=空
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                null, null, null, null,
                "CT-200T", "电机", "功率", "15kW",
                null, null, null, null);
        // 行4: 区域B=电机/转速(部件名留空)
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                null, null, null, null,
                "CT-200T", null, "转速", "1450rpm",
                null, null, null, null);

        // --- 型号 CT-350T ---
        // 行5
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                "CT-S", "CT-350T", "逆流式", "350m³/h",
                "CT-350T", "风机", "直径", "Φ3000mm",
                "CT-350T", "变频器", "品牌", "ABB");
        // 行6
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                null, null, null, null,
                "CT-350T", null, "功率", "11kW",
                "CT-350T", null, "功率", "22kW");
        // 行7
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                null, null, null, null,
                "CT-350T", "填料", "材质", "PVC",
                "CT-350T", "消音器", "降噪等级", "B级");
        // 行8
        rowIdx = fillRow(sheet, rowIdx, dataStyle,
                null, null, null, null,
                "CT-350T", null, "高度", "1200mm",
                null, null, null, null);

        // 设置列宽
        for (int i = 0; i < 12; i++) {
            sheet.setColumnWidth(i, 16 * 256);
        }

        // 写入文件
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            wb.write(fos);
        }
        wb.close();

        System.out.println("测试 Excel 已生成: " + filePath);
    }

    @SuppressWarnings("java:S107")
    private int fillRow(Sheet sheet, int rowIdx, CellStyle style,
                         String series, String model, String type, String waterVolume,
                         String stdModel, String stdItem, String stdParamName, String stdParamValue,
                         String optModel, String optItem, String optParamName, String optParamValue) {
        Row row = sheet.createRow(rowIdx);
        String[] values = {series, model, type, waterVolume,
                stdModel, stdItem, stdParamName, stdParamValue,
                optModel, optItem, optParamName, optParamValue};
        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            if (values[i] != null) {
                cell.setCellValue(values[i]);
            }
            cell.setCellStyle(style);
        }
        return rowIdx + 1;
    }

    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
