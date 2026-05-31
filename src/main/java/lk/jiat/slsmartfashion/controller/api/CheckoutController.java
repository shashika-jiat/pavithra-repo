package lk.jiat.slsmartfashion.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.annotation.IsUser;
import lk.jiat.slsmartfashion.dto.CheckoutRequestDTO;
import lk.jiat.slsmartfashion.service.CheckoutService;
import lk.jiat.slsmartfashion.util.AppUtil;

@Path("/checkout")
public class CheckoutController {

    @IsUser
    @GET
    @Path("/load")
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadCheckoutData(@Context HttpServletRequest request) {
        return Response.ok(new CheckoutService().loadCheckoutData(request)).build();
    }

    @IsUser
    @POST
    @Path("/process")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response processCheckout(String json, @Context HttpServletRequest request) {
        CheckoutRequestDTO dto = AppUtil.GSON.fromJson(json, CheckoutRequestDTO.class);
        return Response.ok(new CheckoutService().processCheckout(dto, request)).build();
    }
}
