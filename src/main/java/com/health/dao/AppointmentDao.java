package com.health.dao;

import com.health.entity.Appointment;
import com.health.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 预约 DAO
 */
public class AppointmentDao {

    private static final String BASE_SELECT =
            "SELECT a.id, a.user_id, a.doctor_id, a.department_id, a.appoint_date, a.time_slot, "
                    + "a.remark, a.status, a.create_time, "
                    + "u.real_name AS patient_name, d.name AS doctor_name, dep.name AS department_name "
                    + "FROM appointment a "
                    + "LEFT JOIN `user` u ON a.user_id = u.id "
                    + "LEFT JOIN doctor d ON a.doctor_id = d.id "
                    + "LEFT JOIN department dep ON a.department_id = dep.id ";

    /**
     * 查询某患者的全部预约记录
     */
    public List<Appointment> findByUserId(Long userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE a.user_id = ? ORDER BY a.appoint_date DESC, a.id DESC";
        List<Appointment> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 查询全部预约记录（管理员）
     */
    public List<Appointment> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY a.appoint_date DESC, a.id DESC";
        List<Appointment> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 新增预约
     */
    public Long insert(Appointment appointment) throws SQLException {
        String sql = "INSERT INTO appointment (user_id, doctor_id, department_id, appoint_date, time_slot, remark, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, appointment.getUserId());
            ps.setLong(2, appointment.getDoctorId());
            ps.setLong(3, appointment.getDepartmentId());
            ps.setDate(4, Date.valueOf(appointment.getAppointDate()));
            ps.setString(5, appointment.getTimeSlot());
            ps.setString(6, appointment.getRemark());
            ps.setString(7, appointment.getStatus() == null ? Appointment.STATUS_BOOKED : appointment.getStatus());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return null;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 判断同一患者同一医生同一日期同一时段是否已存在有效预约
     */
    public boolean existsActive(Long userId, Long doctorId, java.time.LocalDate date, String timeSlot)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointment WHERE user_id = ? AND doctor_id = ? "
                + "AND appoint_date = ? AND time_slot = ? AND status = 'BOOKED'";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setLong(2, doctorId);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, timeSlot);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 取消预约（仅本人可取消）
     */
    public int cancel(Long id, Long userId) throws SQLException {
        String sql = "UPDATE appointment SET status = 'CANCELLED' WHERE id = ? AND user_id = ? AND status = 'BOOKED'";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ps.setLong(2, userId);
            return ps.executeUpdate();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getLong("id"));
        a.setUserId(rs.getLong("user_id"));
        a.setDoctorId(rs.getLong("doctor_id"));
        a.setDepartmentId(rs.getLong("department_id"));
        Date date = rs.getDate("appoint_date");
        if (date != null) {
            a.setAppointDate(date.toLocalDate());
        }
        a.setTimeSlot(rs.getString("time_slot"));
        a.setRemark(rs.getString("remark"));
        a.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) {
            a.setCreateTime(ts.toLocalDateTime());
        }
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        a.setDepartmentName(rs.getString("department_name"));
        return a;
    }
}
