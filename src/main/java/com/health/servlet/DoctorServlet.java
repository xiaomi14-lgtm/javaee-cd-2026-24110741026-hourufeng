package com.health.servlet;

import com.health.dao.DepartmentDao;
import com.health.dao.DoctorDao;
import com.health.entity.Department;
import com.health.entity.Doctor;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 按科室查看医生 Servlet
 */
@WebServlet("/doctors")
public class DoctorServlet extends BaseServlet {

    private final DoctorDao doctorDao = new DoctorDao();
    private final DepartmentDao departmentDao = new DepartmentDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (requireLogin(req, resp) == null) {
            return;
        }
        Long departmentId = parseLong(req.getParameter("departmentId"));
        if (departmentId == null) {
            req.setAttribute("errorMessage", "缺少科室参数");
            forward(req, resp, "error.jsp");
            return;
        }
        try {
            Department department = departmentDao.findById(departmentId);
            if (department == null) {
                req.setAttribute("errorMessage", "科室不存在");
                forward(req, resp, "error.jsp");
                return;
            }
            List<Doctor> doctors = doctorDao.findByDepartmentId(departmentId);
            req.setAttribute("department", department);
            req.setAttribute("doctors", doctors);
            forward(req, resp, "doctors.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "加载医生列表失败，请稍后重试");
        }
    }
}
