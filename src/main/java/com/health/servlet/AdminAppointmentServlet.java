package com.health.servlet;

import com.health.dao.AppointmentDao;
import com.health.entity.Appointment;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 管理员 - 查看全部预约记录 Servlet
 */
@WebServlet("/admin/appointments")
public class AdminAppointmentServlet extends BaseServlet {

    private final AppointmentDao appointmentDao = new AppointmentDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (requireAdmin(req, resp) == null) {
            return;
        }
        try {
            List<Appointment> appointments = appointmentDao.findAll();
            req.setAttribute("appointments", appointments);
            forward(req, resp, "admin-appointments.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "加载预约记录失败，请稍后重试");
        }
    }
}
