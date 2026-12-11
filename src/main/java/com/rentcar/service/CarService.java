package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentcar.common.BusinessException;
import com.rentcar.common.CacheConst;
import com.rentcar.common.PageResult;
import com.rentcar.entity.Car;
import com.rentcar.entity.CarCategory;
import com.rentcar.entity.CarImage;
import com.rentcar.entity.RentalOrder;
import com.rentcar.mapper.CarCategoryMapper;
import com.rentcar.mapper.CarImageMapper;
import com.rentcar.mapper.CarMapper;
import com.rentcar.mapper.RentalOrderMapper;
import com.rentcar.vo.CarVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 车辆业务：查询（含 Redis 缓存）、新增、修改、删除、状态维护
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarService {

    private final CarMapper carMapper;
    private final CarCategoryMapper categoryMapper;
    private final CarImageMapper carImageMapper;
    private final RentalOrderMapper orderMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 车辆分页查询（前台与后台共用）
     */
    public PageResult<CarVO> page(long pageNo, long pageSize, String keyword, Long categoryId,
                                  BigDecimal minPrice, BigDecimal maxPrice, Integer status,
                                  Integer seats, String gearbox, String sort) {
        long current = pageNo < 1 ? 1 : pageNo;
        long size = pageSize < 1 ? 8 : Math.min(pageSize, 50);
        IPage<CarVO> page = carMapper.selectCarPage(new Page<>(current, size),
                keyword, categoryId, minPrice, maxPrice, status, seats, gearbox, sort);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getPages(), page.getRecords());
    }

    /**
     * 车辆详情：优先读取 Redis 缓存
     */
    public CarVO detail(Long id) {
        String key = CacheConst.CAR_DETAIL_PREFIX + id;
        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, CarVO.class);
            } catch (JsonProcessingException e) {
                log.warn("[车辆缓存反序列化失败] id={}", id, e);
            }
        }
        CarVO car = carMapper.selectCarDetail(id);
        if (car == null) {
            throw new BusinessException("车辆不存在或已下架");
        }
        car.setImages(loadImages(id, car.getCoverImage()));
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(car), 30, TimeUnit.MINUTES);
        } catch (JsonProcessingException e) {
            log.warn("[车辆缓存写入失败] id={}", id, e);
        }
        return car;
    }

    /**
     * 首页热门车辆
     */
    public List<CarVO> hotCars(int limit) {
        return carMapper.selectHotCars(limit);
    }

    /**
     * 新增车辆
     */
    public Car save(Car car) {
        checkCategory(car.getCategoryId());
        checkPlateNumber(car.getPlateNumber(), null);
        if (car.getStatus() == null) {
            car.setStatus(1);
        }
        car.setRentCount(0);
        carMapper.insert(car);
        log.info("[新增车辆] id={}, name={}", car.getId(), car.getCarName());
        return car;
    }

    /**
     * 修改车辆
     */
    public Car update(Long id, Car car) {
        Car exists = carMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException("车辆不存在");
        }
        checkCategory(car.getCategoryId());
        checkPlateNumber(car.getPlateNumber(), id);
        car.setId(id);
        carMapper.updateById(car);
        clearCache(id);
        return carMapper.selectById(id);
    }

    /**
     * 删除车辆：存在未完成订单时不允许删除
     */
    public void delete(Long id) {
        Car car = carMapper.selectById(id);
        if (car == null) {
            throw new BusinessException("车辆不存在");
        }
        Long active = orderMapper.selectCount(new LambdaQueryWrapper<RentalOrder>()
                .eq(RentalOrder::getCarId, id)
                .in(RentalOrder::getStatus, Arrays.asList(0, 1, 2)));
        if (active != null && active > 0) {
            throw new BusinessException("该车辆存在进行中的订单，不能删除");
        }
        carMapper.deleteById(id);
        carImageMapper.delete(new LambdaQueryWrapper<CarImage>().eq(CarImage::getCarId, id));
        clearCache(id);
        log.info("[删除车辆] id={}", id);
    }

    /**
     * 车辆图集：按 sort 升序取图，未配置时回退到封面图
     */
    private List<String> loadImages(Long carId, String coverImage) {
        List<CarImage> images = carImageMapper.selectList(new LambdaQueryWrapper<CarImage>()
                .eq(CarImage::getCarId, carId)
                .orderByAsc(CarImage::getSort));
        if (images.isEmpty()) {
            return Collections.singletonList(coverImage);
        }
        return images.stream().map(CarImage::getImageUrl).collect(Collectors.toList());
    }

    /**
     * 修改车辆状态（可租 / 已预定 / 租赁中 / 维护中）
     */
    public void updateStatus(Long id, Integer status) {
        if (status == null || status < 1 || status > 4) {
            throw new BusinessException("车辆状态不合法");
        }
        Car car = carMapper.selectById(id);
        if (car == null) {
            throw new BusinessException("车辆不存在");
        }
        Car update = new Car();
        update.setId(id);
        update.setStatus(status);
        carMapper.updateById(update);
        clearCache(id);
    }

    /**
     * 车辆图集列表（后台维护）
     */
    public List<CarImage> listImages(Long carId) {
        if (carMapper.selectById(carId) == null) {
            throw new BusinessException("车辆不存在");
        }
        return carImageMapper.selectList(new LambdaQueryWrapper<CarImage>()
                .eq(CarImage::getCarId, carId)
                .orderByAsc(CarImage::getSort));
    }

    /**
     * 向车辆图集追加一张图片
     */
    public CarImage addImage(Long carId, String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new BusinessException("图片地址不能为空");
        }
        List<CarImage> images = listImages(carId);
        CarImage image = new CarImage();
        image.setCarId(carId);
        image.setImageUrl(imageUrl.trim());
        image.setSort(images.isEmpty() ? 1 : images.get(images.size() - 1).getSort() + 1);
        carImageMapper.insert(image);
        clearCache(carId);
        log.info("[新增车辆图集] carId={}, url={}", carId, image.getImageUrl());
        return image;
    }

    /**
     * 删除图集图片
     */
    public void deleteImage(Long imageId) {
        CarImage image = carImageMapper.selectById(imageId);
        if (image == null) {
            throw new BusinessException("图片不存在");
        }
        carImageMapper.deleteById(imageId);
        clearCache(image.getCarId());
        log.info("[删除车辆图集] id={}, carId={}", imageId, image.getCarId());
    }

    private void checkCategory(Long categoryId) {
        CarCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException("所选车型分类不存在");
        }
    }

    private void checkPlateNumber(String plateNumber, Long excludeId) {
        LambdaQueryWrapper<Car> wrapper = new LambdaQueryWrapper<Car>()
                .eq(Car::getPlateNumber, plateNumber);
        if (excludeId != null) {
            wrapper.ne(Car::getId, excludeId);
        }
        Long count = carMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("车牌号已存在：" + plateNumber);
        }
    }

    private void clearCache(Long id) {
        redisTemplate.delete(CacheConst.CAR_DETAIL_PREFIX + id);
    }
}
