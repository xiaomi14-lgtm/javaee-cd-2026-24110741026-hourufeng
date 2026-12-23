package com.health.servlet;

import com.health.dao.UserDao;
import com.health.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * 用户注册 Servlet
 */
@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = trim(req.getParameter("password"));
        String confirmPassword = trim(req.getParameter("confirmPassword"));
        String realName = trim(req.getParameter("realName"));
        String phone = trim(req.getParameter("phone"));
        String role = trim(req.getParameter("role"));

        // 表单校验
        if (isBlank(username) || isBlank(password) || isBlank(realName)) {
            backWithError(req, resp, "用户名、密码、真实姓名不能为空", username, realName, phone, role);
            return;
        }
        if (username.length() < 3 || username.length() > 50) {
            backWithError(req, resp, "用户名长度需在 3-50 个字符之间", username, realName, phone, role);
            return;
        }
        if (password.length() < 6) {
            backWithError(req, resp, "密码长度不能少于 6 位", username, realName, phone, role);
            return;
        }
        if (!password.equals(confirmPassword)) {
            backWithError(req, resp, "两次输入的密码不一致", username, realName, phone, role);
            return;
        }
        if (!isBlank(phone) && !phone.matches("^1[3-9]\\d{9}$")) {
            backWithError(req, resp, "手机号格式不正确", username, realName, phone, role);
            return;
        }
        // 角色只允许 PATIENT / ADMIN
        if (!User.ROLE_PATIENT.equals(role) && !User.ROLE_ADMIN.equals(role)) {
            role = User.ROLE_PATIENT;
        }

        try {
            if (userDao.findByUsername(username) != null) {
                backWithError(req, resp, "用户名已存在，请更换", username, realName, phone, role);
                return;
            }
            User user = new User(username, password, realName, phone, role);
            userDao.insert(user);
            req.getSession().setAttribute("flashMessage", "注册成功，请登录");
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "注册失败，请稍后重试");
        }
    }

    private void backWithError(HttpServletRequest req, HttpServletResponse resp, String message,
                               String username, String realName, String phone, String role)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", message);
        req.setAttribute("username", username);
        req.setAttribute("realName", realName);
        req.setAttribute("phone", phone);
        req.setAttribute("role", role);
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }
}
