package com.matrimony.match_service.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);


    @Before("execution(* com.matrimony.match_service.controller.MatchController.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        log.info("===> [AOP PRE-STIMULUS] Executing: {} | Data: {}", 
                joinPoint.getSignature().getName(), 
                Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = "execution(* com.matrimony.match_service.controller.MatchController.*(..))", returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        log.info("<=== [AOP POST-STIMULUS] Finished: {} | Success", joinPoint.getSignature().getName());
    }

    @AfterThrowing(pointcut = "execution(* com.matrimony.match_service.controller.MatchController.*(..))", throwing = "ex")
    public void logError(JoinPoint joinPoint, Throwable ex) {
        log.error("!!! [AOP ERROR] Exception in {}: {}", joinPoint.getSignature().getName(), ex.getMessage());
    }
}