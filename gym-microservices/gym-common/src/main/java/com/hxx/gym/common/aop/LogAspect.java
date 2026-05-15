package com.hxx.gym.common.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LogAspect {

    @Pointcut("@annotation(com.hxx.gym.common.aop.Log)")
    public void logAnnotationPointcut() {}

    @Pointcut("execution(public * com.hxx.gym.*.controller..*.*(..))")
    public void controllerPointcut() {}

    @Around("logAnnotationPointcut()")
    public Object aroundLogAnnotation(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethod(joinPoint, getAnnotation(joinPoint));
    }

    @Around("controllerPointcut()")
    public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        Log logAnnotation = getAnnotation(joinPoint);
        Log effectiveLog = logAnnotation != null ? logAnnotation : defaultControllerLog();
        return logMethod(joinPoint, effectiveLog);
    }

    private Object logMethod(ProceedingJoinPoint joinPoint, Log logConfig) throws Throwable {
        Logger log = LoggerFactory.getLogger(joinPoint.getSignature().getDeclaringType());
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String description = logConfig.value().isEmpty() ? methodName : logConfig.value();

        if (logConfig.logArgs()) {
            log.info("[{}] >>> {}.{} args={}", description, className, methodName,
                    Arrays.toString(joinPoint.getArgs()));
        } else {
            log.info("[{}] >>> {}.{}", description, className, methodName);
        }

        long start = System.currentTimeMillis();
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("[{}] <<< {}.{} FAILED after {}ms: {}", description, className, methodName, elapsed, e.getMessage());
            throw e;
        }
        long elapsed = System.currentTimeMillis() - start;

        if (logConfig.logResult() && result != null) {
            String resultStr = result.toString();
            if (resultStr.length() > 200) {
                resultStr = resultStr.substring(0, 200) + "...";
            }
            log.info("[{}] <<< {}.{} result={} ({}ms)", description, className, methodName, resultStr, elapsed);
        } else {
            log.info("[{}] <<< {}.{} ({}ms)", description, className, methodName, elapsed);
        }

        if (elapsed > 1000) {
            log.warn("[SLOW] {}.{} took {}ms", className, methodName, elapsed);
        }

        return result;
    }

    private Log getAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getMethod().getAnnotation(Log.class);
    }

    private Log defaultControllerLog() {
        return new Log() {
            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() { return Log.class; }
            @Override
            public String value() { return ""; }
            @Override
            public boolean logArgs() { return true; }
            @Override
            public boolean logResult() { return false; }
        };
    }
}
