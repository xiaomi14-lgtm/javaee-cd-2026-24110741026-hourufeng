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
 * 管理员 - 医生管理 Servlet
 * GET  /admin/doctors                      列表
 * GET  /admin/doctors?action=new           新增表单
 * GET  /admin/doctors?action=edit&id=1     编辑表单
 * POST /admin/doctors?action=save          新增/修改
 * POST /admin/doctors?action=delete        删除
 */
@WebServlet("/admin/doctors")
public class AdminDoctorServlet extends BaseServlet {

    private final DoctorDao doctorDao = new DoctorDao();
    private final DepartmentDao departmentDao = new DepartmentDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (requireAdmin(req, resp) == null) {
            return;
        }
        String action = trim(req.getParameter("action"));
        try {
            if ("new".equals(action)) {
                req.setAttribute("departments", departmentDao.findAll());
                forward(req, resp, "admin-doctor-form.jsp");
                return;
            }
            if ("edit".equals(action)) {
                Long id = parseLong(req.getParameter("id"));
                if (id == null) {
                    req.setAttribute("errorMessage", "缺少医生编号");
                    forward(req, resp, "error.jsp");
                    return;
                }
                Doctor doctor = doctorDao.findById(id);
                if (doctor == null) {
                    req.setAttribute("errorMessage", "医生不存在");
                    forward(req, resp, "error.jsp");
                    return;
                }
                req.setAttribute("doctor", doctor);
                req.setAttribute("departments", departmentDao.findAll());
                forward(req, resp, "admin-doctor-form.jsp");
                return;
            }
            List<Doctor> doctors = doctorDao.findAll();
            req.setAttribute("doctors", doctors);
            forward(req, resp, "admin-doctors.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "加载医生管理页面失败，请稍后重试");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (requireAdmin(req, resp) == null) {
            return;
        }
        String action = trim(req.getParameter("action"));
        try {
            if ("delete".equals(action)) {
                Long id = parseLong(req.getParameter("id"));
                if (id == null) {
                    req.setAttribute("errorMessage", "缺少医生编号");
                    forward(req, resp, "error.jsp");
                    return;
                }
                doctorDao.delete(id);
                req.getSession().setAttribute("flashMessage", "医生已删除");
                resp.sendRedirect(req.getContextPath() + "/admin/doctors");
                return;
            }
            if ("save".equals(action)) {
                saveDoctor(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/admin/doctors");
        } catch (SQLException e) {
            handleError(req, resp, e, "操作失败，请稍后重试");
        }
    }

    private void saveDoctor(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, SQLException {
        Long id = parseLong(req.getParameter("id"));
        String name = trim(req.getParameter("name"));
        Long departmentId = parseLong(req.getParameter("departmentId"));
        String title = trim(req.getParameter("title"));
        String specialty = trim(req.getParameter("specialty"));
        String phone = trim(req.getParameter("phone"));

        if (isBlank(name)) {
            backToForm(req, resp, "医生姓名不能为空", id, name, departmentId, title, specialty, phone);
            return;
        }
        if (name.length() > 50) {
            backToForm(req, resp, "医生姓名不能超过 50 个字符", id, name, departmentId, title, specialty, phone);
            return;
        }
        if (departmentId == null) {
            backToForm(req, resp, "请选择所属科室", id, name, departmentId, title, specialty, phone);
            return;
        }
        if (title.length() > 50) {
            backToForm(req, resp, "职称不能超过 50 个字符", id, name, departmentId, title, specialty, phone);
            return;
        }
        if (specialty.length() > 255) {
            backToForm(req, resp, "擅长领域不能超过 255 个字符", id, name, departmentId, title, specialty, phone);
            return;
        }
        if (!isBlank(phone) && !phone.matches("^1[3-9]\\d{9}$")) {
            backToForm(req, resp, "手机号格式不正确", id, name, departmentId, title, specialty, phone);
            return;
        }
        if (departmentDao.findById(departmentId) == null) {
            backToForm(req, resp, "所选科室不存在", id, name, departmentId, title, specialty, phone);
            return;
        }

        Doctor doctor = new Doctor(name, departmentId, title, specialty, phone);
        if (id == null) {
            doctorDao.insert(doctor);
            req.getSession().setAttribute("flashMessage", "医生新增成功");
        } else {
            doctor.setId(id);
            int rows = doctorDao.update(doctor);
            if (rows == 0) {
                req.setAttribute("errorMessage", "医生不存在，修改失败");
                forward(req, resp, "error.jsp");
                return;
            }
            req.getSession().setAttribute("flashMessage", "医生修改成功");
        }
        resp.sendRedirect(req.getContextPath() + "/admin/doctors");
    }

    private void backToForm(HttpServletRequest req, HttpServletResponse resp, String message,
                            Long id, String name, Long departmentId, String title,
                            String specialty, String phone)
            throws ServletException, IOException {
        Doctor doctor = new Doctor(name, departmentId, title, specialty, phone);
        doctor.setId(id);
        req.setAttribute("errorMessage", message);
        req.setAttribute("doctor", doctor);
        try {
            req.setAttribute("departments", departmentDao.findAll());
        } catch (SQLException e) {
            log("加载科室下拉数据失败: " + e.getMessage(), e);
        }
        forward(req, resp, "admin-doctor-form.jsp");
    }
}
