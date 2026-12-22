package com.example.aspect;

import com.example.config.BusinessException;
import com.example.dto.ResultDTO;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ControllerExceptionAspect {

    private static final Logger logger = LoggerFactory.getLogger(ControllerExceptionAspect.class);

    @Pointcut("@within(org.springframework.web.bind.annotation.RestController)")
    public void allRestControllers() {
    }

    @Pointcut("within(com.example.controller.AopDemoController)")
    public void demoController() {
    }

    @Around("demoController()")
    public Object handleDemoException(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        try {
            return joinPoint.proceed();
        } catch (BusinessException be) {
            logger.warn("⚠️  [AopDemo] {} 业务异常: {}", methodName, be.getClass().getSimpleName());
            return ResultDTO.error(400, be.getMessage());
        } catch (IllegalArgumentException iae) {
            logger.warn("⚠️  [AopDemo] {} 参数非法: {}", methodName, iae.getClass().getSimpleName());
            return ResultDTO.error(400, iae.getMessage());
        } catch (Throwable t) {
            logger.error("❌ [AopDemo] {} 未知异常: {}", methodName, t.getClass().getSimpleName());
            return ResultDTO.error(500, "服务器内部错误: " + t.getClass().getSimpleName());
        }
    }

    @Around("allRestControllers() && !demoController()")
    public Object logOtherExceptions(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            return joinPoint.proceed();
        } catch (Throwable t) {
            logger.error("❌ [Controller 异常] {} -> {}",
                    joinPoint.getSignature().toShortString(), t.getClass().getSimpleName());
            throw t;
        }
    }
}
