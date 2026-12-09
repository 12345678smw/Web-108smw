package com.rentcar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 轮播图实体
 */
@Data
@TableName("banner")
public class Banner implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "轮播图标题不能为空")
    private String title;

    @NotBlank(message = "轮播图图片不能为空")
    private String imageUrl;

    private String linkUrl;

    private Integer sort;

    private Integer status;

    private LocalDateTime createTime;
}
