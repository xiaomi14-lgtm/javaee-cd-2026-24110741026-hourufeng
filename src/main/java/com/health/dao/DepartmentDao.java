package com.health.dao;

import com.health.entity.Department;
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
 * 科室 DAO
 */
public class DepartmentDao {

    /**
     * 查询所有科室
     */
    public List<Department> findAll() throws SQLException {
        String sql = "SELECT id, name, description, location, create_time FROM department ORDER BY id";
        List<Department> list = new ArrayList<>();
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
     * 根据ID查询科室
     */
    public Department findById(Long id) throws SQLException {
        String sql = "SELECT id, name, description, location, create_time FROM department WHERE id = ?";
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
     * 根据名称查询科室（用于重名校验）
     */
    public Department findByName(String name) throws SQLException {
        String sql = "SELECT id, name, description, location, create_time FROM department WHERE name = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, name);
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
     * 新增科室
     */
    public Long insert(Department department) throws SQLException {
        String sql = "INSERT INTO department (name, description, location) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, department.getName());
            ps.setString(2, department.getDescription());
            ps.setString(3, department.getLocation());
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
     * 修改科室
     */
    public int update(Department department) throws SQLException {
        String sql = "UPDATE department SET name = ?, description = ?, location = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, department.getName());
            ps.setString(2, department.getDescription());
            ps.setString(3, department.getLocation());
            ps.setLong(4, department.getId());
            return ps.executeUpdate();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 删除科室（关联医生、预约由外键级联删除）
     */
    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM department WHERE id = ?";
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

    private Department mapRow(ResultSet rs) throws SQLException {
        Department d = new Department();
        d.setId(rs.getLong("id"));
        d.setName(rs.getString("name"));
        d.setDescription(rs.getString("description"));
        d.setLocation(rs.getString("location"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) {
            d.setCreateTime(ts.toLocalDateTime());
        }
        return d;
    }
}
