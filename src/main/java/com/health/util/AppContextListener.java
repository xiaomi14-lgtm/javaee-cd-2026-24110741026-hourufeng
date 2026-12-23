package com.health.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * 应用生命周期监听器：在 Web 应用停止时清理数据库相关资源，
 * 避免 Tomcat 热部署/重启时出现 JDBC 驱动未注销、MySQL 清理线程未停止的内存泄漏警告。
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DBUtil.shutdown();
    }
}
