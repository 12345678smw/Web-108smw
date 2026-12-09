package com.rentcar.controller.admin;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.PageResult;
import com.rentcar.common.Result;
import com.rentcar.entity.OperationLog;
import com.rentcar.entity.SysUser;
import com.rentcar.service.AdminQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台用户管理与操作日志
 */
@Tag(name = "15-后台用户与日志")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminQueryService adminQueryService;

    @Operation(summary = "用户分页查询")
    @GetMapping("/users/page")
    public Result<PageResult<SysUser>> userPage(@RequestParam(defaultValue = "1") long pageNo,
                                                @RequestParam(defaultValue = "10") long pageSize,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Integer status) {
        return Result.ok(adminQueryService.pageUsers(pageNo, pageSize, keyword, status));
    }

    @Operation(summary = "启用 / 禁用用户")
    @OpLog(module = "用户管理", operation = "修改用户状态")
    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminQueryService.updateUserStatus(id, status);
        return Result.ok("状态已更新", null);
    }

    @Operation(summary = "操作日志分页查询")
    @GetMapping("/logs/page")
    public Result<PageResult<OperationLog>> logPage(@RequestParam(defaultValue = "1") long pageNo,
                                                    @RequestParam(defaultValue = "10") long pageSize,
                                                    @RequestParam(required = false) String module) {
        return Result.ok(adminQueryService.pageLogs(pageNo, pageSize, module));
    }
}
