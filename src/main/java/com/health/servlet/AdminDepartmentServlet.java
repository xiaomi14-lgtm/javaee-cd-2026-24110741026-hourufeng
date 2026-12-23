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
 * 管理员 - 科室管理 Servlet
 * GET  /admin/departments            列表
 * GET  /admin/departments?action=edit&id=1  编辑表单
 * POST /admin/departments?action=save       新增/修改
 * POST /admin/departments?action=delete     删除
 */
@WebServlet("/admin/departments")
public class AdminDepartmentServlet extends BaseServlet {

    private final DepartmentDao departmentDao = new DepartmentDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (requireAdmin(req, resp) == null) {
            return;
        }
        String action = trim(req.getParameter("action"));
        try {
            if ("edit".equals(action)) {
                Long id = parseLong(req.getParameter("id"));
                if (id == null) {
                    req.setAttribute("errorMessage", "缺少科室编号");
                    forward(req, resp, "error.jsp");
                    return;
                }
                Department department = departmentDao.findById(id);
                if (department == null) {
                    req.setAttribute("errorMessage", "科室不存在");
                    forward(req, resp, "error.jsp");
                    return;
                }
                req.setAttribute("department", department);
                forward(req, resp, "admin-department-form.jsp");
                return;
            }
            if ("new".equals(action)) {
                forward(req, resp, "admin-department-form.jsp");
                return;
            }
            List<Department> departments = departmentDao.findAll();
            req.setAttribute("departments", departments);
            forward(req, resp, "admin-departments.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "加载科室管理页面失败，请稍后重试");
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
                    req.setAttribute("errorMessage", "缺少科室编号");
                    forward(req, resp, "error.jsp");
                    return;
                }
                departmentDao.delete(id);
                req.getSession().setAttribute("flashMessage", "科室已删除");
                resp.sendRedirect(req.getContextPath() + "/admin/departments");
                return;
            }
            if ("save".equals(action)) {
                saveDepartment(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/admin/departments");
        } catch (SQLException e) {
            handleError(req, resp, e, "操作失败，请稍后重试");
        }
    }

    private void saveDepartment(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, SQLException {
        Long id = parseLong(req.getParameter("id"));
        String name = trim(req.getParameter("name"));
        String description = trim(req.getParameter("description"));
        String location = trim(req.getParameter("location"));

        if (isBlank(name)) {
            backToForm(req, resp, "科室名称不能为空", id, name, description, location);
            return;
        }
        if (name.length() > 50) {
            backToForm(req, resp, "科室名称不能超过 50 个字符", id, name, description, location);
            return;
        }
        if (description.length() > 255) {
            backToForm(req, resp, "科室简介不能超过 255 个字符", id, name, description, location);
            return;
        }
        if (location.length() > 100) {
            backToForm(req, resp, "科室位置不能超过 100 个字符", id, name, description, location);
            return;
        }

        Department existing = departmentDao.findByName(name);
        if (existing != null && (id == null || !existing.getId().equals(id))) {
            backToForm(req, resp, "科室名称已存在", id, name, description, location);
            return;
        }

        Department department = new Department(name, description, location);
        if (id == null) {
            departmentDao.insert(department);
            req.getSession().setAttribute("flashMessage", "科室新增成功");
        } else {
            department.setId(id);
            int rows = departmentDao.update(department);
            if (rows == 0) {
                req.setAttribute("errorMessage", "科室不存在，修改失败");
                forward(req, resp, "error.jsp");
                return;
            }
            req.getSession().setAttribute("flashMessage", "科室修改成功");
        }
        resp.sendRedirect(req.getContextPath() + "/admin/departments");
    }

    private void backToForm(HttpServletRequest req, HttpServletResponse resp, String message,
                            Long id, String name, String description, String location)
            throws ServletException, IOException {
        Department department = new Department(name, description, location);
        department.setId(id);
        req.setAttribute("errorMessage", message);
        req.setAttribute("department", department);
        forward(req, resp, "admin-department-form.jsp");
    }
}
