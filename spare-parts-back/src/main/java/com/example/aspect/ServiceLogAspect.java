package com.example.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Aspect
@Component
public class ServiceLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(ServiceLogAspect.class);

    @Pointcut("execution(public * com.example.service.*.*(..))")
    public void serviceMethods() {
    }

    @Around("serviceMethods()")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();

        logger.info("========== [Service 调用开始] {} ==========", methodName);

        long start = System.currentTimeMillis();
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable throwable) {
            long cost = System.currentTimeMillis() - start;
            logger.error("  ❌ 异常抛出: {}, 耗时: {} ms", throwable.getClass().getSimpleName(), cost);
            throw throwable;
        }

        long cost = System.currentTimeMillis() - start;
        logger.info("========== [Service 调用结束] {} 耗时 {} ms ==========", methodName, cost);

        return result;
    }
}
