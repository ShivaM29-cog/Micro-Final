package com.cognizant.userservice.aspect;


import com.cognizant.userservice.dao.UserRepository;
import com.cognizant.userservice.entity.User;
import com.cognizant.userservice.exception.ResourceNotFoundException;
import com.cognizant.userservice.fiegnclient.AuditLogClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(propagation= Propagation.REQUIRES_NEW)
public class LogService {
    @Autowired
    private AuditLogClient auditLogClient;
    @Autowired
    private UserRepository userRepository;
    @Transactional(propagation= Propagation.REQUIRES_NEW)
    public void savelog(String username,String action,String resource)
    {

        User user=userRepository.findByEmail(username);
        if(user==null) {
            System.out.println("akash");
            throw new ResourceNotFoundException("Email Not Found");
        }
        auditLogClient.log(user.getUserID(),action,resource);
    }
}
