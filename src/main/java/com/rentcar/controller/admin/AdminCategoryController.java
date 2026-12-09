package com.rentcar.controller.admin;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.Result;
import com.rentcar.entity.CarCategory;
import com.rentcar.service.CategoryService;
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
 * 后台车型分类管理
 */
@Tag(name = "12-后台分类管理")
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "分类列表")
    @GetMapping
    public Result<List<CarCategory>> list() {
        return Result.ok(categoryService.list(null));
    }

    @Operation(summary = "新增分类")
    @OpLog(module = "分类管理", operation = "新增分类")
    @PostMapping
    public Result<CarCategory> save(@Valid @RequestBody CarCategory category) {
        return Result.ok("新增成功", categoryService.save(category));
    }

    @Operation(summary = "修改分类")
    @OpLog(module = "分类管理", operation = "修改分类")
    @PutMapping("/{id}")
    public Result<CarCategory> update(@PathVariable Long id, @Valid @RequestBody CarCategory category) {
        return Result.ok("修改成功", categoryService.update(id, category));
    }

    @Operation(summary = "删除分类")
    @OpLog(module = "分类管理", operation = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok("删除成功", null);
    }
}
