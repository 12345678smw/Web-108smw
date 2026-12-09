package com.rentcar.vo;

import com.rentcar.entity.RentalOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单展示对象（含车辆、用户信息）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderVO extends RentalOrder {

    private String carName;

    private String coverImage;

    private String plateNumber;

    private String username;

    private String userNickname;

    /**
     * 是否已评价：1已评价 0未评价
     */
    private Integer reviewed;
}
