// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
package vn.ltm;
import java.io.*;
import java.util.concurrent.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
@WebServlet("/jobs")
public class JobServlet extends HttpServlet {
    private String owner(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (String)session.getAttribute("user");
    }
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String user = owner(req);
        if (user == null) { resp.sendError(401); return; }
        String input = req.getParameter("input");
        if (input == null || input.length() > 4096) { resp.sendError(400); return; }
        Jobs jobs = (Jobs)getServletContext().getAttribute("jobs");
        try {
            Jobs.Job job = jobs.submit(user, input);
            resp.setStatus(202); resp.setContentType("text/plain;charset=UTF-8");
            resp.setHeader("Location", req.getContextPath() + "/jobs?id=" + job.id);
            resp.getWriter().print(job.id); // Kết thúc request ngay, worker còn chạy.
        } catch (RejectedExecutionException e) { resp.sendError(503, "BUSY"); }
    }
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String user = owner(req), id = req.getParameter("id");
        if (user == null) { resp.sendError(401); return; }
        if (id == null) { resp.sendError(400); return; }
        Jobs.Job job = ((Jobs)getServletContext().getAttribute("jobs")).find(id, user);
        if (job == null) { resp.sendError(404); return; }
        resp.setContentType("text/plain;charset=UTF-8"); resp.setHeader("Cache-Control", "no-store");
        String state = job.state;
        resp.getWriter().print(state + (state.equals("DONE") ? "\n" + job.result : ""));
    }
}
