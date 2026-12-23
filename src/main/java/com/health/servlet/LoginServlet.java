package com.health.servlet;

import com.health.dao.UserDao;
import com.health.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * 用户登录 Servlet
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = trim(req.getParameter("password"));

        if (isBlank(username) || isBlank(password)) {
            req.setAttribute("errorMessage", "用户名和密码不能为空");
            req.setAttribute("username", username);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        try {
            User user = userDao.findByUsername(username);
            if (user == null || !user.getPassword().equals(password)) {
                req.setAttribute("errorMessage", "用户名或密码错误");
                req.setAttribute("username", username);
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }
            // 防止会话固定攻击：登录成功后重建 session
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(SESSION_USER, user);

            if (user.isAdmin()) {
                resp.sendRedirect(req.getContextPath() + "/admin/departments");
            } else {
                resp.sendRedirect(req.getContextPath() + "/departments");
            }
        } catch (SQLException e) {
            handleError(req, resp, e, "登录失败，请稍后重试");
        }
    }
}
