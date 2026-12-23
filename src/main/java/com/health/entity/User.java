package com.health.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类（患者 / 管理员）
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROLE_PATIENT = "PATIENT";
    public static final String ROLE_ADMIN = "ADMIN";

    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String role;
    private LocalDateTime createTime;

    public User() {
    }

    public User(String username, String password, String realName, String phone, String role) {
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.phone = phone;
        this.role = role;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(this.role);
    }

    public boolean isPatient() {
        return ROLE_PATIENT.equalsIgnoreCase(this.role);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', realName='" + realName
                + "', role='" + role + "'}";
    }
}
