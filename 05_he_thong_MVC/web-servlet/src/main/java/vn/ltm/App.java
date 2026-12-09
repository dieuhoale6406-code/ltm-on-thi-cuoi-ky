package vn.ltm;
import javax.servlet.*;
import javax.servlet.annotation.*;
@WebListener
public class App implements ServletContextListener {
    public void contextInitialized(ServletContextEvent e) { e.getServletContext().setAttribute("jobs", new Jobs()); }
    public void contextDestroyed(ServletContextEvent e) { ((Jobs)e.getServletContext().getAttribute("jobs")).close(); }
}
