package com.campus.library.config;

import com.campus.library.common.OperationLog;
import com.campus.library.entity.SysLog;
import com.campus.library.security.LoginUser;
import com.campus.library.security.UserContext;
import com.campus.library.service.LogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 操作日志切面：拦截标注 @OperationLog 的接口方法，
 * 记录操作人、模块、耗时、IP 与执行结果，异常不影响主流程。
 */
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);
    private static final int MAX_PARAM_LENGTH = 2000;

    private final LogService logService;
    private final ObjectMapper objectMapper;

    public OperationLogAspect(LogService logService, ObjectMapper objectMapper) {
        this.logService = logService;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(com.campus.library.common.OperationLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        OperationLog annotation = signature.getMethod().getAnnotation(OperationLog.class);
        long start = System.currentTimeMillis();
        String result = "0";
        try {
            return point.proceed();
        } catch (Throwable e) {
            result = "1";
            throw e;
        } finally {
            try {
                SysLog entity = new SysLog();
                LoginUser user = UserContext.get();
                entity.setUsername(user == null ? "匿名" : user.getUsername());
                entity.setModule(annotation == null ? "" : annotation.module());
                entity.setOperation(annotation == null ? "" : annotation.value());
                entity.setMethod(signature.toShortString());
                entity.setParams(buildParams(point.getArgs()));
                entity.setIp(currentIp());
                entity.setCostMs((int) (System.currentTimeMillis() - start));
                entity.setResult(result);
                entity.setCreateTime(LocalDateTime.now());
                logService.save(entity);
            } catch (Exception e) {
                log.warn("记录操作日志失败: {}", e.getMessage());
            }
        }
    }

    private String buildParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        Object[] filtered = Arrays.stream(args)
                .filter(a -> !(a instanceof HttpServletRequest) && !(a instanceof HttpServletResponse))
                .toArray();
        try {
            String json = objectMapper.writeValueAsString(filtered);
            return json.length() > MAX_PARAM_LENGTH ? json.substring(0, MAX_PARAM_LENGTH) : json;
        } catch (Exception e) {
            return Arrays.toString(filtered);
        }
    }

    private String currentIp() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "";
        }
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        return (ip == null || ip.isBlank()) ? request.getRemoteAddr() : ip.split(",")[0].trim();
    }
}
