package io.openmessaging.hub.security;

import io.openmessaging.hub.core.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * 用户详情服务实现类
 * 用于加载用户详情信息
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Loading user details for username: {}", username);
        
        // 实际应用中应从数据库查询用户信息
        // 这里简化处理，创建一个测试用户
        User user = new User();
        user.setId("1");
        user.setUsername(username);
        user.setPassword("$2a$10$wZ8eJZ8eJZ8eJZ8eJZ8eJZ8eJZ8eJZ8eJZ8eJZ8eJZ8eJZ8eJZ8"); // 密码：123456
        user.setRealName("测试用户");
        user.setDepartmentId("1");
        user.setDepartmentName("测试部门");
        user.setEmail("test@example.com");
        user.setPhone("13800138000");
        user.setEnabled(true);
        
        if (user == null) {
            logger.error("User not found: {}", username);
            throw new UsernameNotFoundException("User not found: " + username);
        }
        
        logger.debug("User details loaded successfully for username: {}", username);
        
        // 创建Spring Security用户详情
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(new ArrayList<>()) // 这里可以添加用户角色和权限
                .build();
    }
}