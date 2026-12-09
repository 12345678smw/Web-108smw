package com.rentcar.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装
 */
@Data
public class PageResult<T> implements Serializable {

    private Long total;
    private Long pageNo;
    private Long pageSize;
    private Long pages;
    private List<T> list;

    public PageResult() {
    }

    public PageResult(Long total, Long pageNo, Long pageSize, Long pages, List<T> list) {
        this.total = total;
        this.pageNo = pageNo;
        this.pageSize = pageSize;
        this.pages = pages;
        this.list = list;
    }
}
