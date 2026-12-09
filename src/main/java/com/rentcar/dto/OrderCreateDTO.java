package com.rentcar.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.FutureOrPresent;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 创建租赁订单参数
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "请选择车辆")
    private Long carId;

    @NotNull(message = "请选择取车日期")
    @FutureOrPresent(message = "取车日期不能早于今天")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "请选择还车日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @NotBlank(message = "联系人不能为空")
    @Size(max = 20, message = "联系人姓名过长")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String contactPhone;

    @Size(max = 200, message = "备注不能超过200个字符")
    private String remark;
}
