package com.health.servlet;

import com.health.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet 基类：提供登录校验、角色校验、参数解析等公共方法。
 */
public abstract class BaseServlet extends HttpServlet {

    public static final String SESSION_USER = "loginUser";

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    /**
     * 获取当前登录用户，未登录返回 null
     */
    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(SESSION_USER);
        return obj instanceof User ? (User) obj : null;
    }

    /**
     * 要求登录，未登录则重定向到登录页并返回 null
     */
    protected User requireLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return null;
        }
        return user;
    }

    /**
     * 要求管理员身份，不满足则返回错误页并返回 null
     */
    protected User requireAdmin(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        User user = requireLogin(req, resp);
        if (user == null) {
            return null;
        }
        if (!user.isAdmin()) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorMessage", "无权限访问：该功能仅管理员可用。");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
            return null;
        }
        return user;
    }

    /**
     * 解析 Long 参数，非法返回 null
     */
    protected Long parseLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 去除首尾空白，null 返回空串
     */
    protected String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * 判断字符串是否为空
     */
    protected boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * 转发到 /WEB-INF/views 下的 JSP
     */
    protected void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    /**
     * 统一错误处理：记录日志并转发到错误页
     */
    protected void handleError(HttpServletRequest req, HttpServletResponse resp, Exception e,
                               String userMessage) throws ServletException, IOException {
        log("请求处理失败: " + e.getMessage(), e);
        req.setAttribute("errorMessage", userMessage);
        forward(req, resp, "error.jsp");
    }
}
