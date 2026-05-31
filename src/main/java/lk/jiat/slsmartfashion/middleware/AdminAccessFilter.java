package lk.jiat.slsmartfashion.middleware;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;


public class AdminAccessFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("adminId") instanceof Integer) {
            chain.doFilter(req, res);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/sign-in.html");
    }
}
