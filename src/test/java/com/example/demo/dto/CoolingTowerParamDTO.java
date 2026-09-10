package com.example.demo.dto;

import lombok.Data;

/**
 * 冷却塔参数键值对
 */
@Data
public class CoolingTowerParamDTO {

    /** 参数名 */
    private String paramName;

    /** 参数值 */
    private String paramValue;
}
