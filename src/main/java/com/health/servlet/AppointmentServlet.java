package com.health.servlet;

import com.health.dao.AppointmentDao;
import com.health.dao.DepartmentDao;
import com.health.dao.DoctorDao;
import com.health.entity.Appointment;
import com.health.entity.Department;
import com.health.entity.Doctor;
import com.health.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 预约 Servlet：
 * GET  /appointment/new  显示预约表单
 * POST /appointment/new  提交预约
 * GET  /appointment/list 查看我的预约
 * POST /appointment/cancel 取消预约
 */
@WebServlet("/appointment/*")
public class AppointmentServlet extends BaseServlet {

    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final DepartmentDao departmentDao = new DepartmentDao();
    private final DoctorDao doctorDao = new DoctorDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = requireLogin(req, resp);
        if (user == null) {
            return;
        }
        String path = req.getPathInfo();
        if (path == null || "/".equals(path) || "/list".equals(path)) {
            listMyAppointments(req, resp, user);
        } else if ("/new".equals(path)) {
            showNewForm(req, resp);
        } else {
            req.setAttribute("errorMessage", "页面不存在");
            forward(req, resp, "error.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = requireLogin(req, resp);
        if (user == null) {
            return;
        }
        String path = req.getPathInfo();
        if ("/new".equals(path)) {
            createAppointment(req, resp, user);
        } else if ("/cancel".equals(path)) {
            cancelAppointment(req, resp, user);
        } else {
            req.setAttribute("errorMessage", "页面不存在");
            forward(req, resp, "error.jsp");
        }
    }

    private void listMyAppointments(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        try {
            List<Appointment> appointments = appointmentDao.findByUserId(user.getId());
            req.setAttribute("appointments", appointments);
            forward(req, resp, "my-appointments.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "加载预约记录失败，请稍后重试");
        }
    }

    private void showNewForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Department> departments = departmentDao.findAll();
            req.setAttribute("departments", departments);
            Long departmentId = parseLong(req.getParameter("departmentId"));
            if (departmentId != null) {
                req.setAttribute("selectedDepartmentId", departmentId);
                req.setAttribute("doctors", doctorDao.findByDepartmentId(departmentId));
            }
            req.setAttribute("today", LocalDate.now().toString());
            forward(req, resp, "appointment-form.jsp");
        } catch (SQLException e) {
            handleError(req, resp, e, "加载预约表单失败，请稍后重试");
        }
    }

    private void createAppointment(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Long departmentId = parseLong(req.getParameter("departmentId"));
        Long doctorId = parseLong(req.getParameter("doctorId"));
        String dateStr = trim(req.getParameter("appointDate"));
        String timeSlot = trim(req.getParameter("timeSlot"));
        String remark = trim(req.getParameter("remark"));

        // 表单校验
        if (departmentId == null || doctorId == null) {
            backToForm(req, resp, "请选择科室和医生", departmentId);
            return;
        }
        if (isBlank(dateStr)) {
            backToForm(req, resp, "请选择预约日期", departmentId);
            return;
        }
        LocalDate appointDate;
        try {
            appointDate = LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            backToForm(req, resp, "预约日期格式不正确", departmentId);
            return;
        }
        if (appointDate.isBefore(LocalDate.now())) {
            backToForm(req, resp, "预约日期不能早于今天", departmentId);
            return;
        }
        if (!"上午".equals(timeSlot) && !"下午".equals(timeSlot)) {
            backToForm(req, resp, "请选择预约时段", departmentId);
            return;
        }
        if (remark.length() > 255) {
            backToForm(req, resp, "备注内容不能超过 255 个字符", departmentId);
            return;
        }

        try {
            Doctor doctor = doctorDao.findById(doctorId);
            if (doctor == null) {
                backToForm(req, resp, "所选医生不存在", departmentId);
                return;
            }
            if (!doctor.getDepartmentId().equals(departmentId)) {
                backToForm(req, resp, "所选医生不属于该科室", departmentId);
                return;
            }
            if (appointmentDao.existsActive(user.getId(), doctorId, appointDate, timeSlot)) {
                backToForm(req, resp, "您已预约该医生同一时段，请勿重复预约", departmentId);
                return;
            }
            Appointment appointment = new Appointment();
            appointment.setUserId(user.getId());
            appointment.setDoctorId(doctorId);
            appointment.setDepartmentId(departmentId);
            appointment.setAppointDate(appointDate);
            appointment.setTimeSlot(timeSlot);
            appointment.setRemark(remark);
            appointment.setStatus(Appointment.STATUS_BOOKED);
            appointmentDao.insert(appointment);

            req.getSession().setAttribute("flashMessage", "预约成功！");
            resp.sendRedirect(req.getContextPath() + "/appointment/list");
        } catch (SQLException e) {
            handleError(req, resp, e, "提交预约失败，请稍后重试");
        }
    }

    private void cancelAppointment(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Long id = parseLong(req.getParameter("id"));
        if (id == null) {
            req.setAttribute("errorMessage", "缺少预约编号");
            forward(req, resp, "error.jsp");
            return;
        }
        try {
            int rows = appointmentDao.cancel(id, user.getId());
            if (rows > 0) {
                req.getSession().setAttribute("flashMessage", "预约已取消");
            } else {
                req.getSession().setAttribute("flashMessage", "该预约无法取消（可能已取消或不存在）");
            }
            resp.sendRedirect(req.getContextPath() + "/appointment/list");
        } catch (SQLException e) {
            handleError(req, resp, e, "取消预约失败，请稍后重试");
        }
    }

    private void backToForm(HttpServletRequest req, HttpServletResponse resp, String message,
                            Long departmentId) throws ServletException, IOException {
        req.setAttribute("errorMessage", message);
        try {
            req.setAttribute("departments", departmentDao.findAll());
            if (departmentId != null) {
                req.setAttribute("selectedDepartmentId", departmentId);
                req.setAttribute("doctors", doctorDao.findByDepartmentId(departmentId));
            }
        } catch (SQLException e) {
            log("回填预约表单数据失败: " + e.getMessage(), e);
        }
        req.setAttribute("today", LocalDate.now().toString());
        forward(req, resp, "appointment-form.jsp");
    }
}
