package com.rentcar.controller.admin;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.Result;
import com.rentcar.entity.Banner;
import com.rentcar.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 后台轮播图管理
 */
@Tag(name = "13-后台轮播图管理")
@RestController
@RequestMapping("/api/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerService bannerService;

    @Operation(summary = "轮播图列表")
    @GetMapping
    public Result<List<Banner>> list() {
        return Result.ok(bannerService.adminList());
    }

    @Operation(summary = "新增轮播图")
    @OpLog(module = "轮播图管理", operation = "新增轮播图")
    @PostMapping
    public Result<Banner> save(@Valid @RequestBody Banner banner) {
        return Result.ok("新增成功", bannerService.save(banner));
    }

    @Operation(summary = "修改轮播图")
    @OpLog(module = "轮播图管理", operation = "修改轮播图")
    @PutMapping("/{id}")
    public Result<Banner> update(@PathVariable Long id, @Valid @RequestBody Banner banner) {
        return Result.ok("修改成功", bannerService.update(id, banner));
    }

    @Operation(summary = "删除轮播图")
    @OpLog(module = "轮播图管理", operation = "删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.ok("删除成功", null);
    }
}
