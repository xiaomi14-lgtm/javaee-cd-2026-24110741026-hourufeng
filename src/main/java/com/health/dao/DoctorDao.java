package com.health.dao;

import com.health.entity.Doctor;
import com.health.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 医生 DAO
 */
public class DoctorDao {

    private static final String BASE_SELECT =
            "SELECT d.id, d.name, d.department_id, d.title, d.specialty, d.phone, d.create_time, "
                    + "dep.name AS department_name "
                    + "FROM doctor d LEFT JOIN department dep ON d.department_id = dep.id ";

    /**
     * 查询所有医生（含科室名称）
     */
    public List<Doctor> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY d.id";
        List<Doctor> list = new ArrayList<>();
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
     * 按科室查询医生
     */
    public List<Doctor> findByDepartmentId(Long departmentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.department_id = ? ORDER BY d.id";
        List<Doctor> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, departmentId);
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
     * 根据ID查询医生
     */
    public Doctor findById(Long id) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 新增医生
     */
    public Long insert(Doctor doctor) throws SQLException {
        String sql = "INSERT INTO doctor (name, department_id, title, specialty, phone) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, doctor.getName());
            ps.setLong(2, doctor.getDepartmentId());
            ps.setString(3, doctor.getTitle());
            ps.setString(4, doctor.getSpecialty());
            ps.setString(5, doctor.getPhone());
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
     * 修改医生
     */
    public int update(Doctor doctor) throws SQLException {
        String sql = "UPDATE doctor SET name = ?, department_id = ?, title = ?, specialty = ?, phone = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, doctor.getName());
            ps.setLong(2, doctor.getDepartmentId());
            ps.setString(3, doctor.getTitle());
            ps.setString(4, doctor.getSpecialty());
            ps.setString(5, doctor.getPhone());
            ps.setLong(6, doctor.getId());
            return ps.executeUpdate();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 删除医生
     */
    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM doctor WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            return ps.executeUpdate();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setId(rs.getLong("id"));
        d.setName(rs.getString("name"));
        d.setDepartmentId(rs.getLong("department_id"));
        d.setDepartmentName(rs.getString("department_name"));
        d.setTitle(rs.getString("title"));
        d.setSpecialty(rs.getString("specialty"));
        d.setPhone(rs.getString("phone"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) {
            d.setCreateTime(ts.toLocalDateTime());
        }
        return d;
    }
}
