package com.rentcar.controller.admin;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.PageResult;
import com.rentcar.common.Result;
import com.rentcar.entity.Car;
import com.rentcar.entity.CarImage;
import com.rentcar.service.CarService;
import com.rentcar.vo.CarVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * 后台车辆管理
 */
@Tag(name = "11-后台车辆管理")
@RestController
@RequestMapping("/api/admin/cars")
@RequiredArgsConstructor
public class AdminCarController {

    private final CarService carService;

    @Operation(summary = "车辆分页查询")
    @GetMapping("/page")
    public Result<PageResult<CarVO>> page(@RequestParam(defaultValue = "1") long pageNo,
                                          @RequestParam(defaultValue = "10") long pageSize,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Long categoryId,
                                          @RequestParam(required = false) BigDecimal minPrice,
                                          @RequestParam(required = false) BigDecimal maxPrice,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(defaultValue = "default") String sort) {
        return Result.ok(carService.page(pageNo, pageSize, keyword, categoryId, minPrice, maxPrice, status, null, null, sort));
    }

    @Operation(summary = "车辆详情")
    @GetMapping("/{id}")
    public Result<CarVO> detail(@PathVariable Long id) {
        return Result.ok(carService.detail(id));
    }

    @Operation(summary = "新增车辆")
    @OpLog(module = "车辆管理", operation = "新增车辆")
    @PostMapping
    public Result<Car> save(@Valid @RequestBody Car car) {
        return Result.ok("新增成功", carService.save(car));
    }

    @Operation(summary = "修改车辆")
    @OpLog(module = "车辆管理", operation = "修改车辆")
    @PutMapping("/{id}")
    public Result<Car> update(@PathVariable Long id, @Valid @RequestBody Car car) {
        return Result.ok("修改成功", carService.update(id, car));
    }

    @Operation(summary = "删除车辆")
    @OpLog(module = "车辆管理", operation = "删除车辆")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carService.delete(id);
        return Result.ok("删除成功", null);
    }

    @Operation(summary = "查询车辆图集")
    @GetMapping("/{id}/images")
    public Result<List<CarImage>> images(@PathVariable Long id) {
        return Result.ok(carService.listImages(id));
    }

    @Operation(summary = "新增图集图片")
    @OpLog(module = "车辆管理", operation = "新增车辆图集")
    @PostMapping("/{id}/images")
    public Result<CarImage> addImage(@PathVariable Long id, @RequestParam String imageUrl) {
        return Result.ok("添加成功", carService.addImage(id, imageUrl));
    }

    @Operation(summary = "删除图集图片")
    @OpLog(module = "车辆管理", operation = "删除车辆图集")
    @DeleteMapping("/{id}/images/{imageId}")
    public Result<Void> deleteImage(@PathVariable Long id, @PathVariable Long imageId) {
        carService.deleteImage(imageId);
        return Result.ok("删除成功", null);
    }

    @Operation(summary = "修改车辆状态")
    @OpLog(module = "车辆管理", operation = "修改车辆状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        carService.updateStatus(id, status);
        return Result.ok("状态已更新", null);
    }
}
