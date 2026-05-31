package lk.jiat.slsmartfashion.controller.api;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.entity.Admin;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import org.hibernate.Session;


@Path("/auth")
public class AdminLoginController {

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(String json, @Context HttpServletRequest request) {
        JsonObject body = AppUtil.GSON.fromJson(json, JsonObject.class);
        JsonObject res  = new JsonObject();

        String email    = body.has("email")    ? body.get("email").getAsString().trim().toLowerCase() : "";
        String password = body.has("password") ? body.get("password").getAsString() : "";

        if (email.isEmpty() || password.isEmpty()) {
            res.addProperty("status",  false);
            res.addProperty("message", "Email and password are required!");
            return Response.ok(AppUtil.GSON.toJson(res)).build();
        }

        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            Admin admin = s.createNamedQuery("Admin.getByEmail", Admin.class)
                    .setParameter("email", email)
                    .getSingleResultOrNull();

            if (admin == null || !admin.getPassword().equals(password)) {
                res.addProperty("status",  false);
                res.addProperty("message", "Invalid email or password!");
                return Response.ok(AppUtil.GSON.toJson(res)).build();
            }


            HttpSession old = request.getSession(false);
            if (old != null) old.invalidate();


            HttpSession session = request.getSession(true);
            session.setAttribute("adminId",   (Integer) admin.getId());
            session.setAttribute("adminName", admin.getFullName());

            res.addProperty("status",    true);
            res.addProperty("message",   "Admin login successful!");
            res.addProperty("adminName", admin.getFullName());

        } catch (Exception e) {
            e.printStackTrace();
            res.addProperty("status",  false);
            res.addProperty("message", "Login error: " + e.getMessage());
        } finally {
            s.close();
        }
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @GET
    @Path("/logout")
    @Produces(MediaType.APPLICATION_JSON)
    public Response logout(@Context HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        JsonObject res = new JsonObject();
        res.addProperty("status",  true);
        res.addProperty("message", "Logged out successfully!");
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @GET
    @Path("/me")
    @Produces(MediaType.APPLICATION_JSON)
    public Response me(@Context HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        JsonObject res = new JsonObject();
        if (session != null && session.getAttribute("adminId") instanceof Integer) {
            res.addProperty("status",    true);
            res.addProperty("adminName", (String) session.getAttribute("adminName"));
        } else {
            res.addProperty("status",  false);
            res.addProperty("message", "Not logged in");
        }
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }
}
