package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentcar.common.BusinessException;
import com.rentcar.common.CacheConst;
import com.rentcar.entity.Banner;
import com.rentcar.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 轮播图业务（前台列表使用 Redis 缓存）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BannerService {

    private final BannerMapper bannerMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public List<Banner> list() {
        String cached = redisTemplate.opsForValue().get(CacheConst.BANNER_LIST);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Banner.class));
            } catch (JsonProcessingException e) {
                log.warn("[轮播图缓存反序列化失败]", e);
            }
        }
        List<Banner> banners = bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .orderByAsc(Banner::getSort));
        try {
            redisTemplate.opsForValue().set(CacheConst.BANNER_LIST,
                    objectMapper.writeValueAsString(banners), 10, TimeUnit.MINUTES);
        } catch (JsonProcessingException e) {
            log.warn("[轮播图缓存写入失败]", e);
        }
        return banners;
    }

    public List<Banner> adminList() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort));
    }

    public Banner save(Banner banner) {
        if (banner.getStatus() == null) {
            banner.setStatus(1);
        }
        if (banner.getSort() == null) {
            banner.setSort(0);
        }
        bannerMapper.insert(banner);
        clearCache();
        return banner;
    }

    public Banner update(Long id, Banner banner) {
        if (bannerMapper.selectById(id) == null) {
            throw new BusinessException("轮播图不存在");
        }
        banner.setId(id);
        bannerMapper.updateById(banner);
        clearCache();
        return banner;
    }

    public void delete(Long id) {
        bannerMapper.deleteById(id);
        clearCache();
    }

    private void clearCache() {
        redisTemplate.delete(CacheConst.BANNER_LIST);
    }
}
