package lk.jiat.slsmartfashion.controller.api;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.entity.Order;
import lk.jiat.slsmartfashion.entity.Status;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import lk.jiat.slsmartfashion.util.PayHereUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

@Path("/payments")
public class PaymentGatewayController {

    @POST
    @Path("/notify")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response notify(MultivaluedMap<String, String> form) {
        if (!PayHereUtil.validateNotify(form)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        String orderId = form.getFirst("order_id");
        String statusCode = form.getFirst("status_code");

        Session s = HibernateUtil.getSessionFactory().openSession();
        Order order = s.createQuery("FROM Order o WHERE o.payhereOrderId=:orderId", Order.class)
                .setParameter("orderId", orderId).getSingleResultOrNull();

        if (order != null) {
            Transaction tx = s.beginTransaction();
            try {
                String statusValue = "2".equals(statusCode) ? Status.Type.APPROVED.toString() : Status.Type.REJECTED.toString();
                Status newStatus = s.createNamedQuery("Status.findByValue", Status.class)
                        .setParameter("value", statusValue).getSingleResult();
                order.setStatus(newStatus);

                // Reduce stock if payment successful
                if ("2".equals(statusCode)) {
                    order.getOrderItems().forEach(oi -> {
                        oi.getProduct().setQty(Math.max(0, oi.getProduct().getQty() - oi.getQty()));
                        s.merge(oi.getProduct());
                    });
                    // Clear cart
                    List<lk.jiat.slsmartfashion.entity.Cart> carts = s.createQuery("FROM Cart c WHERE c.user=:user",
                            lk.jiat.slsmartfashion.entity.Cart.class).setParameter("user", order.getUser()).getResultList();
                    carts.forEach(s::remove);
                }
                s.merge(order);
                tx.commit();
            } catch (Exception e) {
                tx.rollback();
            }
        }
        s.close();
        return Response.ok().build();
    }

    @GET
    @Path("/return")
    public Response paymentReturn(@QueryParam("order_id") String orderId, @Context HttpServletRequest request) {
        return Response.temporaryRedirect(
                java.net.URI.create(request.getContextPath() + "/checkout.html?status=success")).build();
    }

    @GET
    @Path("/cancel")
    public Response paymentCancel(@QueryParam("order_id") String orderId, @Context HttpServletRequest request) {
        return Response.temporaryRedirect(
                java.net.URI.create(request.getContextPath() + "/checkout.html?status=cancel")).build();
    }
}
