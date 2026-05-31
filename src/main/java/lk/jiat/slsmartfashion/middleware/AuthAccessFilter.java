package lk.jiat.slsmartfashion.middleware;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;


public class AuthAccessFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
        } else {
            chain.doFilter(req, res);
            response.setHeader("Cache-Control", "no-cache, no-store, revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);
        }
    }
}
