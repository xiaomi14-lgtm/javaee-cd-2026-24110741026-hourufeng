/* 医疗健康门诊预约服务系统 前端校验脚本 */

function validateLogin() {
    var username = document.getElementById('username');
    var password = document.getElementById('password');
    if (!username.value.trim()) {
        alert('请输入用户名');
        username.focus();
        return false;
    }
    if (!password.value.trim()) {
        alert('请输入密码');
        password.focus();
        return false;
    }
    return true;
}

function validateRegister() {
    var username = document.getElementById('username');
    var password = document.getElementById('password');
    var confirmPassword = document.getElementById('confirmPassword');
    var realName = document.getElementById('realName');
    var phone = document.getElementById('phone');

    if (!username.value.trim() || username.value.trim().length < 3) {
        alert('用户名长度不能少于 3 个字符');
        username.focus();
        return false;
    }
    if (!password.value || password.value.length < 6) {
        alert('密码长度不能少于 6 位');
        password.focus();
        return false;
    }
    if (password.value !== confirmPassword.value) {
        alert('两次输入的密码不一致');
        confirmPassword.focus();
        return false;
    }
    if (!realName.value.trim()) {
        alert('请输入真实姓名');
        realName.focus();
        return false;
    }
    if (phone.value.trim() && !/^1[3-9]\d{9}$/.test(phone.value.trim())) {
        alert('手机号格式不正确');
        phone.focus();
        return false;
    }
    return true;
}

function validateAppointment() {
    var departmentId = document.getElementById('departmentId');
    var doctorId = document.getElementById('doctorId');
    var appointDate = document.getElementById('appointDate');

    if (!departmentId.value) {
        alert('请选择科室');
        departmentId.focus();
        return false;
    }
    if (!doctorId.value) {
        alert('请选择医生');
        doctorId.focus();
        return false;
    }
    if (!appointDate.value) {
        alert('请选择预约日期');
        appointDate.focus();
        return false;
    }
    var today = new Date();
    today.setHours(0, 0, 0, 0);
    var selected = new Date(appointDate.value + 'T00:00:00');
    if (selected < today) {
        alert('预约日期不能早于今天');
        appointDate.focus();
        return false;
    }
    return true;
}
