package lk.jiat.slsmartfashion.controller.api;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.annotation.IsAdmin;
import lk.jiat.slsmartfashion.entity.*;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

@IsAdmin
@Path("/admin")
public class AdminController {

    @GET
    @Path("/dashboard")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDashboard() {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        long totalUsers = s.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
        long totalProducts = s.createQuery("SELECT COUNT(p) FROM Product p", Long.class).getSingleResult();
        long totalOrders = s.createQuery("SELECT COUNT(o) FROM Order o", Long.class).getSingleResult();
        Double revenue = s.createQuery("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status.value=:s", Double.class)
                .setParameter("s", Status.Type.APPROVED.toString()).getSingleResult();
        s.close();
        res.addProperty("status", true);
        res.addProperty("totalUsers", totalUsers);
        res.addProperty("totalProducts", totalProducts);
        res.addProperty("totalOrders", totalOrders);
        res.addProperty("totalRevenue", revenue != null ? revenue : 0);
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @GET
    @Path("/users")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllUsers() {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<User> users = s.createQuery("FROM User u ORDER BY u.id DESC", User.class).getResultList();
        List<JsonObject> userList = new ArrayList<>();
        for (User u : users) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", u.getId());
            obj.addProperty("firstName", u.getFirstName());
            obj.addProperty("lastName", u.getLastName());
            obj.addProperty("email", u.getEmail());
            obj.addProperty("status", u.getStatus().getValue());
            obj.addProperty("isAdmin", u.isAdmin());
            obj.addProperty("profileImage", u.getProfileImage() != null ? u.getProfileImage() : "");
            userList.add(obj);
        }
        s.close();
        res.addProperty("status", true);
        res.add("users", AppUtil.GSON.toJsonTree(userList));
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @GET
    @Path("/orders")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllOrders() {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<Order> orders = s.createQuery("FROM Order o ORDER BY o.id DESC", Order.class).getResultList();
        List<JsonObject> orderList = new ArrayList<>();
        for (Order o : orders) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", o.getId());
            obj.addProperty("orderId", o.getPayhereOrderId());
            obj.addProperty("userName", o.getUser().getFirstName() + " " + o.getUser().getLastName());
            obj.addProperty("userEmail", o.getUser().getEmail());
            obj.addProperty("status", o.getStatus().getValue());
            obj.addProperty("total", o.getTotalAmount());
            obj.addProperty("delivery", o.getDeliveryType().getName());
            obj.addProperty("itemCount", o.getOrderItems().size());
            obj.addProperty("createdAt", o.getCreatedAt() != null ? o.getCreatedAt().toString() : "");
            orderList.add(obj);
        }
        s.close();
        res.addProperty("status", true);
        res.add("orders", AppUtil.GSON.toJsonTree(orderList));
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @GET
    @Path("/orders/{id}/invoice")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getInvoice(@PathParam("id") int orderId) {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        Order order = s.find(Order.class, orderId);
        if (order == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Order not found!");
            s.close();
            return Response.ok(AppUtil.GSON.toJson(res)).build();
        }
        JsonObject invoice = new JsonObject();
        invoice.addProperty("orderId", order.getPayhereOrderId());
        invoice.addProperty("customerName", order.getUser().getFirstName() + " " + order.getUser().getLastName());
        invoice.addProperty("customerEmail", order.getUser().getEmail());
        invoice.addProperty("status", order.getStatus().getValue());
        invoice.addProperty("deliveryType", order.getDeliveryType().getName());
        invoice.addProperty("deliveryPrice", order.getDeliveryType().getPrice());
        invoice.addProperty("totalAmount", order.getTotalAmount());
        invoice.addProperty("createdAt", order.getCreatedAt() != null ? order.getCreatedAt().toString() : "");

        List<JsonObject> items = new ArrayList<>();
        for (OrderItem oi : order.getOrderItems()) {
            JsonObject item = new JsonObject();
            item.addProperty("productName", oi.getProduct().getName());
            item.addProperty("qty", oi.getQty());
            item.addProperty("price", oi.getPrice());
            item.addProperty("subtotal", oi.getQty() * oi.getPrice());
            items.add(item);
        }
        invoice.add("items", AppUtil.GSON.toJsonTree(items));
        s.close();
        res.addProperty("status", true);
        res.add("invoice", invoice);
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @PUT
    @Path("/orders/{id}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateOrderStatus(@PathParam("id") int orderId, String json) {
        JsonObject req = AppUtil.GSON.fromJson(json, JsonObject.class);
        String statusValue = req.get("status").getAsString();
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        Order order = s.find(Order.class, orderId);
        if (order == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Order not found!");
        } else {
            Status newStatus = s.createNamedQuery("Status.findByValue", Status.class)
                    .setParameter("value", statusValue).getSingleResult();
            Transaction tx = s.beginTransaction();
            try {
                order.setStatus(newStatus);
                s.merge(order);
                tx.commit();
                res.addProperty("status", true);
                res.addProperty("message", "Order status updated!");
            } catch (Exception e) {
                tx.rollback();
                res.addProperty("status", false);
                res.addProperty("message", "Update failed!");
            }
        }
        s.close();
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }
}
