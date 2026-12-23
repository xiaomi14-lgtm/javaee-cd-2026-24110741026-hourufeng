package com.health.servlet;

import com.health.dao.DepartmentDao;
import com.health.entity.Department;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 科室列表 Servlet（所有登录用户可查看）
 */
@WebServlet("/departments")
public class DepartmentServlet extends BaseServlet {

    private final DepartmentDao departmentDao = new DepartmentDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (requireLogin(req, resp) == null) {
            return;
        }
        try {
            List<Department> departments = departmentDao.findAll();
            req.setAttribute("departments", departments);
            forward(req, resp, "departments.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "加载科室列表失败，请稍后重试");
        }
    }
}
