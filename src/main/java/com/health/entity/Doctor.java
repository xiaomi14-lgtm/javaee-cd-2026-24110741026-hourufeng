package com.health.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 医生实体类
 */
public class Doctor implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Long departmentId;
    /** 关联查询字段：科室名称 */
    private String departmentName;
    private String title;
    private String specialty;
    private String phone;
    private LocalDateTime createTime;

    public Doctor() {
    }

    public Doctor(String name, Long departmentId, String title, String specialty, String phone) {
        this.name = name;
        this.departmentId = departmentId;
        this.title = title;
        this.specialty = specialty;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Doctor{id=" + id + ", name='" + name + "', departmentId=" + departmentId + "}";
    }
}
