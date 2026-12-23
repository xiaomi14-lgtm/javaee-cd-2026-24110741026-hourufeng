package com.health.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体类
 */
public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_BOOKED = "BOOKED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_FINISHED = "FINISHED";

    private Long id;
    private Long userId;
    private Long doctorId;
    private Long departmentId;
    private LocalDate appointDate;
    private String timeSlot;
    private String remark;
    private String status;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String patientName;
    private String doctorName;
    private String departmentName;

    public Appointment() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public LocalDate getAppointDate() {
        return appointDate;
    }

    public void setAppointDate(LocalDate appointDate) {
        this.appointDate = appointDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    /** 状态中文描述，供 JSP 展示 */
    public String getStatusText() {
        if (STATUS_BOOKED.equals(status)) {
            return "已预约";
        }
        if (STATUS_CANCELLED.equals(status)) {
            return "已取消";
        }
        if (STATUS_FINISHED.equals(status)) {
            return "已完成";
        }
        return status == null ? "" : status;
    }

    @Override
    public String toString() {
        return "Appointment{id=" + id + ", userId=" + userId + ", doctorId=" + doctorId
                + ", appointDate=" + appointDate + ", status='" + status + "'}";
    }
}
