package lk.jiat.slsmartfashion.listener;

import jakarta.servlet.*;
import lk.jiat.slsmartfashion.util.HibernateUtil;

public class ContextPathListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        HibernateUtil.getSessionFactory(); // warm up
        System.out.println("SL Smart Fashion application started!");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateUtil.shutdown();
        System.out.println("SL Smart Fashion application stopped.");
    }
}
