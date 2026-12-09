package com.rentcar.common;

/**
 * Redis 缓存 key 常量
 */
public class CacheConst {

    /**
     * 登录令牌：rc:token:{token} -> LoginUser JSON
     */
    public static final String TOKEN_PREFIX = "rc:token:";

    /**
     * 车辆详情缓存：rc:car:detail:{id}
     */
    public static final String CAR_DETAIL_PREFIX = "rc:car:detail:";

    /**
     * 轮播图列表缓存
     */
    public static final String BANNER_LIST = "rc:banner:list";

    private CacheConst() {
    }
}
