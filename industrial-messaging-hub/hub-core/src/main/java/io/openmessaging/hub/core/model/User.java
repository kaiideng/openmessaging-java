package io.openmessaging.hub.core.model;

/**
 * 用户类
 * 用于表示政务用户信息
 */
public class User {
    
    private String id;
    private String username;
    private String password;
    private String realName;
    private String departmentId;
    private String email;
    private String phone;
    private boolean enabled;
    
    public User() {}
    
    public User(String id, String username, String password, String realName, String departmentId, String email, String phone, boolean enabled) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.departmentId = departmentId;
        this.email = email;
        this.phone = phone;
        this.enabled = enabled;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public String getDepartmentId() {
        return departmentId;
    }
    
    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", realName='" + realName + '\'' +
                ", departmentId='" + departmentId + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", enabled=" + enabled +
                '}';
    }
}