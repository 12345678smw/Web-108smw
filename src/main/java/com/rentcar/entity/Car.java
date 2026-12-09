package com.rentcar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 车辆实体
 */
@Data
@TableName("car")
public class Car implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotNull(message = "请选择车型分类")
    private Long categoryId;

    @NotBlank(message = "车辆名称不能为空")
    private String carName;

    @NotBlank(message = "车辆品牌不能为空")
    private String brand;

    private String model;

    @NotBlank(message = "车牌号不能为空")
    private String plateNumber;

    private String coverImage;

    @NotNull(message = "座位数不能为空")
    @Min(value = 2, message = "座位数至少为2座")
    private Integer seats;

    private String gearbox;

    private String fuelType;

    @NotNull(message = "日租金不能为空")
    @DecimalMin(value = "0.01", message = "日租金必须大于0")
    private BigDecimal dailyPrice;

    @DecimalMin(value = "0", message = "押金不能为负数")
    private BigDecimal deposit;

    /**
     * 1可租 2已预定 3租赁中 4维护中
     */
    private Integer status;

    private BigDecimal mileage;

    private String description;

    private Integer rentCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
