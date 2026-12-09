package com.rentcar.controller;

import com.rentcar.common.Result;
import com.rentcar.common.UserContext;
import com.rentcar.dto.ProfileDTO;
import com.rentcar.entity.SysUser;
import com.rentcar.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 当前登录用户接口
 */
@Tag(name = "02-用户中心接口")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @Operation(summary = "查询当前登录用户")
    @GetMapping("/profile")
    public Result<SysUser> profile() {
        return Result.ok(authService.getCurrentUser(UserContext.getUserId()));
    }

    @Operation(summary = "修改个人资料")
    @PutMapping("/profile")
    public Result<SysUser> updateProfile(@Valid @RequestBody ProfileDTO dto) {
        return Result.ok("资料修改成功", authService.updateProfile(UserContext.getUserId(), dto));
    }
}
