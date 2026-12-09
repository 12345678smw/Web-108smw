package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentcar.common.BusinessException;
import com.rentcar.common.CacheConst;
import com.rentcar.common.LoginUser;
import com.rentcar.dto.LoginDTO;
import com.rentcar.dto.ProfileDTO;
import com.rentcar.dto.RegisterDTO;
import com.rentcar.entity.SysUser;
import com.rentcar.mapper.SysUserMapper;
import com.rentcar.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证业务：注册、登录、退出、个人资料
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.token-expire-minutes:120}")
    private long tokenExpireMinutes;

    /**
     * 用户注册
     */
    public LoginVO register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("该账号已被注册，请更换账号");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setIdCard(StringUtils.hasText(dto.getIdCard()) ? dto.getIdCard() : null);
        user.setRole("user");
        user.setStatus(1);
        userMapper.insert(user);
        log.info("[用户注册] username={}, id={}", user.getUsername(), user.getId());

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(dto.getUsername());
        loginDTO.setPassword(dto.getPassword());
        return login(loginDTO);
    }

    /**
     * 登录：账号密码校验通过后生成 token 存入 Redis
     */
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
        try {
            redisTemplate.opsForValue().set(CacheConst.TOKEN_PREFIX + token,
                    objectMapper.writeValueAsString(loginUser), tokenExpireMinutes, TimeUnit.MINUTES);
        } catch (JsonProcessingException e) {
            throw new BusinessException("登录状态保存失败，请稍后重试");
        }
        log.info("[用户登录] username={}, role={}", user.getUsername(), user.getRole());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        return vo;
    }

    /**
     * 退出登录：删除 Redis 中的 token
     */
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            redisTemplate.delete(CacheConst.TOKEN_PREFIX + token);
        }
    }

    /**
     * 查询当前登录用户信息
     */
    public SysUser getCurrentUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    /**
     * 修改个人资料
     */
    public SysUser updateProfile(Long userId, ProfileDTO dto) {
        SysUser user = getCurrentUser(userId);
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setAvatar(dto.getAvatar());
        userMapper.updateById(user);
        return user;
    }
}
