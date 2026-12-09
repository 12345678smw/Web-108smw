package com.rentcar.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentcar.common.CacheConst;
import com.rentcar.common.LoginUser;
import com.rentcar.common.Result;
import com.rentcar.common.ResultCode;
import com.rentcar.common.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

/**
 * 登录拦截器：校验 Redis 中的 token，并区分普通用户与管理员权限
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.token-expire-minutes:120}")
    private long tokenExpireMinutes;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("token");
        if (!StringUtils.hasText(token)) {
            String authorization = request.getHeader("Authorization");
            if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
                token = authorization.substring(7);
            }
        }
        if (!StringUtils.hasText(token)) {
            writeJson(response, Result.fail(ResultCode.UNAUTHORIZED.getCode(), "请先登录后再操作"));
            return false;
        }

        String key = CacheConst.TOKEN_PREFIX + token;
        String json = redisTemplate.opsForValue().get(key);
        if (!StringUtils.hasText(json)) {
            writeJson(response, Result.fail(ResultCode.UNAUTHORIZED.getCode(), "登录状态已过期，请重新登录"));
            return false;
        }

        try {
            LoginUser loginUser = objectMapper.readValue(json, LoginUser.class);
            // 滑动续期，避免使用过程中掉线
            redisTemplate.expire(key, tokenExpireMinutes, TimeUnit.MINUTES);
            UserContext.set(loginUser);

            String uri = request.getRequestURI();
            if (uri.startsWith("/api/admin") && !"admin".equals(loginUser.getRole())) {
                log.warn("[权限不足] user={}, uri={}", loginUser.getUsername(), uri);
                writeJson(response, Result.fail(ResultCode.FORBIDDEN));
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("[token 解析失败] token={}", token, e);
            writeJson(response, Result.fail(ResultCode.UNAUTHORIZED));
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    @SneakyThrows
    private void writeJson(HttpServletResponse response, Result<?> result) {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
