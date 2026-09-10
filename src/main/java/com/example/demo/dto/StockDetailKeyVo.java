package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.Date;

@EqualsAndHashCode
@AllArgsConstructor
@Getter
public class StockDetailKeyVo {

    private final String palletBatchCode;
    private final Long locationId;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private final Date productDate;

    public static StockDetailKeyVo of(
            String palletBatchCode,
            Long locationId,
            Date productDate
    ) {
        return new StockDetailKeyVo(
            palletBatchCode,
            locationId,
            productDate
        );
    }
}
