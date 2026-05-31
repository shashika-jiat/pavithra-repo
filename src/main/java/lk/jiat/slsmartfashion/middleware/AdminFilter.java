package lk.jiat.slsmartfashion.middleware;

import jakarta.annotation.Priority;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import lk.jiat.slsmartfashion.annotation.IsAdmin;

import java.io.IOException;


@Provider
@Priority(Priorities.AUTHORIZATION)
@IsAdmin
public class AdminFilter implements ContainerRequestFilter {

    @Context
    private HttpServletRequest request;

    @Override
    public void filter(ContainerRequestContext ctx) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("adminId") instanceof Integer) {
            return;
        }
        ctx.abortWith(
            Response.status(Response.Status.UNAUTHORIZED)
                .entity("{\"status\":false,\"message\":\"Unauthorized!\"}")
                .type("application/json")
                .build()
        );
    }
}
