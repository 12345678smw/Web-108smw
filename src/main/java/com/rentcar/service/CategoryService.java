package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rentcar.common.BusinessException;
import com.rentcar.entity.Car;
import com.rentcar.entity.CarCategory;
import com.rentcar.mapper.CarCategoryMapper;
import com.rentcar.mapper.CarMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车型分类业务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CarCategoryMapper categoryMapper;
    private final CarMapper carMapper;

    public List<CarCategory> list(Integer status) {
        LambdaQueryWrapper<CarCategory> wrapper = new LambdaQueryWrapper<CarCategory>()
                .eq(status != null, CarCategory::getStatus, status)
                .orderByAsc(CarCategory::getSort);
        return categoryMapper.selectList(wrapper);
    }

    public CarCategory save(CarCategory category) {
        checkName(category.getName(), null);
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        categoryMapper.insert(category);
        return category;
    }

    public CarCategory update(Long id, CarCategory category) {
        CarCategory exists = categoryMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException("分类不存在");
        }
        checkName(category.getName(), id);
        category.setId(id);
        categoryMapper.updateById(category);
        return category;
    }

    public void delete(Long id) {
        Long count = carMapper.selectCount(new LambdaQueryWrapper<Car>().eq(Car::getCategoryId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该分类下还有车辆，不能删除");
        }
        categoryMapper.deleteById(id);
        log.info("[删除分类] id={}", id);
    }

    private void checkName(String name, Long excludeId) {
        LambdaQueryWrapper<CarCategory> wrapper = new LambdaQueryWrapper<CarCategory>()
                .eq(CarCategory::getName, name);
        if (excludeId != null) {
            wrapper.ne(CarCategory::getId, excludeId);
        }
        Long count = categoryMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("分类名称已存在：" + name);
        }
    }
}
