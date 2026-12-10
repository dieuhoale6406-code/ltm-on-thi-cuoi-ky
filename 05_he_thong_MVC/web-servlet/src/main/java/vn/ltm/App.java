// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
package vn.ltm;
import javax.servlet.*;
import javax.servlet.annotation.*;
@WebListener
public class App implements ServletContextListener {
    public void contextInitialized(ServletContextEvent e) { e.getServletContext().setAttribute("jobs", new Jobs()); }
    public void contextDestroyed(ServletContextEvent e) { ((Jobs)e.getServletContext().getAttribute("jobs")).close(); }
}
