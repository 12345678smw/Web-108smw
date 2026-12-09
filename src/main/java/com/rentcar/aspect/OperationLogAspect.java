package com.rentcar.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentcar.annotation.OpLog;
import com.rentcar.common.LoginUser;
import com.rentcar.common.UserContext;
import com.rentcar.entity.OperationLog;
import com.rentcar.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志切面：记录管理端增删改操作的账号、IP、参数、耗时
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OpLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            success = false;
            throw e;
        } finally {
            saveLog(joinPoint, opLog, success, System.currentTimeMillis() - start);
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OpLog opLog, boolean success, long cost) {
        try {
            OperationLog entity = new OperationLog();
            LoginUser user = UserContext.get();
            if (user != null) {
                entity.setUserId(user.getId());
                entity.setUsername(user.getUsername());
            }
            entity.setModule(opLog.module());
            entity.setOperation(opLog.operation());
            entity.setCostTime(cost);
            entity.setSuccess(success ? 1 : 0);

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                entity.setRequestMethod(request.getMethod());
                entity.setIp(getIp(request));
            }

            String params = buildParams(joinPoint.getArgs());
            entity.setParams(params.length() > 1000 ? params.substring(0, 1000) : params);
            operationLogMapper.insert(entity);
        } catch (Exception e) {
            // 日志记录失败不能影响主业务
            log.warn("[操作日志记录失败] {}", e.getMessage());
        }
    }

    private String buildParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        List<Object> list = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null
                    || arg instanceof HttpServletRequest
                    || arg instanceof HttpServletResponse
                    || arg instanceof MultipartFile
                    || arg instanceof BindingResult) {
                continue;
            }
            list.add(arg);
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return String.valueOf(list);
        }
    }

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
    }
}
