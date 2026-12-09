package com.rentcar.vo;

import com.rentcar.entity.Car;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 车辆展示对象（含分类名称、评分统计）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CarVO extends Car {

    private String categoryName;

    private BigDecimal avgScore;

    private Integer reviewCount;
}
