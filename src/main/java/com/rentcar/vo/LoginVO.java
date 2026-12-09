package com.rentcar.vo;

import lombok.Data;

/**
 * 登录成功返回对象
 */
@Data
public class LoginVO {

    private String token;

    private Long id;

    private String username;

    private String nickname;

    private String avatar;

    private String role;
}
