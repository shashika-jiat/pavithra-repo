package lk.jiat.slsmartfashion.controller.api;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.annotation.IsUser;
import lk.jiat.slsmartfashion.dto.UserDTO;
import lk.jiat.slsmartfashion.service.UserService;
import lk.jiat.slsmartfashion.util.AppUtil;

@Path("/users")
public class UserController {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(String json) {
        UserDTO dto = AppUtil.GSON.fromJson(json, UserDTO.class);
        return Response.ok(new UserService().register(dto)).build();
    }

    @Path("/login")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(String json, @Context HttpServletRequest request) {
        UserDTO dto = AppUtil.GSON.fromJson(json, UserDTO.class);
        return Response.ok(new UserService().login(dto, request)).build();
    }

    @IsUser
    @Path("/logout")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response logout(@Context HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        JsonObject res = new JsonObject();
        res.addProperty("status", true);
        res.addProperty("message", "Logged out successfully!");
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @IsUser
    @Path("/profile")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getProfile(@Context HttpServletRequest request) {
        return Response.ok(new UserService().getProfile(request)).build();
    }

    @IsUser
    @Path("/profile")
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateProfile(String json, @Context HttpServletRequest request) {
        UserDTO dto = AppUtil.GSON.fromJson(json, UserDTO.class);
        return Response.ok(new UserService().updateProfile(dto, request)).build();
    }

    @Path("/forgot-password")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response forgotPassword(String json) {
        JsonObject obj = AppUtil.GSON.fromJson(json, JsonObject.class);
        String email = obj.has("email") ? obj.get("email").getAsString() : "";
        return Response.ok(new UserService().forgotPassword(email)).build();
    }

    @Path("/reset-password")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response resetPassword(String json) {
        JsonObject obj = AppUtil.GSON.fromJson(json, JsonObject.class);
        String token = obj.has("token") ? obj.get("token").getAsString() : "";
        String password = obj.has("password") ? obj.get("password").getAsString() : "";
        return Response.ok(new UserService().resetPassword(token, password)).build();
    }
}
