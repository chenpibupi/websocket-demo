package com.example.demo.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * 冷却塔部件明细 (标配/选配通用)
 */
@Data
public class CoolingTowerItemDTO {

    /** 关联的冷却塔型号 (外键) */
    private String towerModel;

    /** 部件名称 */
    private String itemName;

    /** 该部件下的参数列表 */
    private List<CoolingTowerParamDTO> params = new ArrayList<>();
}
