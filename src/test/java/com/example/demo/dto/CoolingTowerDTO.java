package com.example.demo.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * 冷却塔主对象 — 聚合后的三层嵌套结构
 *
 * JSON 示例:
 * {
 *   "series": "CT-S",
 *   "model": "CT-200T",
 *   "type": "横流式",
 *   "waterVolume": "200m³/h",
 *   "standardItems": [
 *     {
 *       "towerModel": "CT-200T",
 *       "itemName": "风机",
 *       "params": [
 *         { "paramName": "直径", "paramValue": "Φ2400mm" },
 *         { "paramName": "功率", "paramValue": "7.5kW" }
 *       ]
 *     }
 *   ],
 *   "optionalItems": [
 *     {
 *       "towerModel": "CT-200T",
 *       "itemName": "消音器",
 *       "params": [
 *         { "paramName": "降噪等级", "paramValue": "A级" }
 *       ]
 *     }
 *   ]
 * }
 */
@Data
public class CoolingTowerDTO {

    /** 系列 */
    private String series;

    /** 型号 (业务主键) */
    private String model;

    /** 类型 */
    private String type;

    /** 水量 */
    private String waterVolume;

    /** 标配项明细 */
    private List<CoolingTowerItemDTO> standardItems = new ArrayList<>();

    /** 选配项明细 */
    private List<CoolingTowerItemDTO> optionalItems = new ArrayList<>();
}
