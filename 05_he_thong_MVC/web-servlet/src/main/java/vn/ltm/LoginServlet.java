// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
package vn.ltm;
import java.io.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    // Tài khoản demo để học session: alice/demo hoặc bob/demo.
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String user = req.getParameter("user"), password = req.getParameter("password");
        if (!("alice".equals(user) || "bob".equals(user)) || !"demo".equals(password)) { resp.sendError(401); return; }
        HttpSession old = req.getSession(false); if (old != null) old.invalidate();
        req.getSession(true).setAttribute("user", user); resp.sendRedirect("index.jsp");
    }
}
