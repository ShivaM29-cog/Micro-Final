package com.cognizant.userservice.aspect;


import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class AuditAspect {
  @Autowired
  LogService logService;

    @Pointcut("execution(* com.cognizant.userservice.service.UserService.*(..)) && " + "!execution(* com.cognizant.userservice.service.UserService.findUserByUsername(..)) && " + "!execution(* com.cognizant.userservice.service.UserService.findAuthUserByUsername(..))")
    public void userServiceMethods(){}


    @Around("userServiceMethods()")
    public Object logAudit(ProceedingJoinPoint jp) throws Throwable
    {
        String methodName=jp.getSignature().getName();
        String resource=jp.getTarget().getClass().getSimpleName().replace("Service","").replace("$$SpringCGLIB$$0","");
        String username= SecurityContextHolder.getContext().getAuthentication().getName();
        String action=deriveAction(methodName);
        log.info(methodName);
        if(action.equals("FIND")) {
            Object [] params=jp.getArgs();
            username = (String) params[0];

        }
        log.info("username:"+username);
        Object result=null;
        try{
            result=jp.proceed();
        }
        catch(Exception e)
        {
            if(!methodName.equals("register"))
                logService.savelog(username,action+"_FAILED",resource);
            throw e;
        }
        if(!methodName.equals("register"))
            logService.savelog(username,action,resource);
        return result;
    }
    public String deriveAction(String methodName)
    {
        switch (methodName)
        {
            case "getUsers": return "VIEW_ALL";
            case "updateStatus": return "UPDATE_STATUS";
            case "findDoctorsBySpecialization": return "VIEW_DOCTORS_SPECIALIZED";
            case "register": return "CREATE";
            case "findUserByUsername": return "FIND";
            default: return methodName.toUpperCase();
        }
    }


}
