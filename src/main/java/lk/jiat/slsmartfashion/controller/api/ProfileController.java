package lk.jiat.slsmartfashion.controller.api;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.annotation.IsUser;
import lk.jiat.slsmartfashion.entity.User;
import lk.jiat.slsmartfashion.service.FileUploadService;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.InputStream;

import com.google.gson.JsonObject;

@IsUser
@Path("/profile")
public class ProfileController {

    @POST
    @Path("/upload-image")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadProfileImage(
            @FormDataParam("image") InputStream imageStream,
            @FormDataParam("image") FormDataContentDisposition fileDetail,
            @Context HttpServletRequest request,
            @Context ServletContext ctx) {

        User sessionUser = (User) request.getSession(false).getAttribute("user");
        JsonObject res = new JsonObject();

        try {
            FileUploadService fus = new FileUploadService(ctx);

            org.glassfish.jersey.media.multipart.ContentDisposition cd =
                new org.glassfish.jersey.media.multipart.ContentDisposition(
                    "form-data; name=\"image\"; filename=\"" + fileDetail.getFileName() + "\"");
            FileUploadService.FileItem item = fus.uploadFile("profile/" + sessionUser.getId(), imageStream, cd);

            Session s = HibernateUtil.getSessionFactory().openSession();
            User user = s.find(User.class, sessionUser.getId());
            user.setProfileImage(item.getFullUrl());
            Transaction tx = s.beginTransaction();
            s.merge(user);
            tx.commit();
            request.getSession().setAttribute("user", user);
            s.close();

            res.addProperty("status", true);
            res.addProperty("imageUrl", item.getFullUrl());
            res.addProperty("message", "Profile image updated!");
        } catch (Exception e) {
            res.addProperty("status", false);
            res.addProperty("message", "Upload failed: " + e.getMessage());
        }
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @GET
    @Path("/orders")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrders(@Context HttpServletRequest request) {
        User sessionUser = (User) request.getSession(false).getAttribute("user");
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        var orders = s.createQuery("FROM Order o WHERE o.user.id=:uid ORDER BY o.createdAt DESC",
                lk.jiat.slsmartfashion.entity.Order.class)
                .setParameter("uid", sessionUser.getId()).getResultList();

        java.util.List<JsonObject> orderList = new java.util.ArrayList<>();
        for (var order : orders) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", order.getId());
            obj.addProperty("orderId", order.getPayhereOrderId());
            obj.addProperty("status", order.getStatus().getValue());
            obj.addProperty("total", order.getTotalAmount());
            obj.addProperty("delivery", order.getDeliveryType().getName());
            obj.addProperty("createdAt", order.getCreatedAt() != null ? order.getCreatedAt().toString() : "");
            obj.addProperty("itemCount", order.getOrderItems().size());
            orderList.add(obj);
        }
        s.close();
        res.addProperty("status", true);
        res.add("orders", AppUtil.GSON.toJsonTree(orderList));
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }
}
