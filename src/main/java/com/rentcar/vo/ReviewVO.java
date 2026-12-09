package com.rentcar.vo;

import com.rentcar.entity.Review;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评价展示对象（含用户昵称、车辆名称）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReviewVO extends Review {

    private String nickname;

    private String avatar;

    private String carName;
}
