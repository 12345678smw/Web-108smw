package com.rentcar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 车辆图集实体
 */
@Data
@TableName("car_image")
public class CarImage implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long carId;

    private String imageUrl;

    private Integer sort;

    private LocalDateTime createTime;
}
