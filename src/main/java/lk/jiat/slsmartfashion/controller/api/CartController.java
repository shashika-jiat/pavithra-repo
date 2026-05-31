package lk.jiat.slsmartfashion.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.service.CartService;

@Path("/cart")
public class CartController {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCart(@Context HttpServletRequest request) {
        return Response.ok(new CartService().getCartItems(request)).build();
    }

    @Path("/add")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response addToCart(
            @QueryParam("productId") String productId,
            @QueryParam("qty") @DefaultValue("1") String qty,
            @Context HttpServletRequest request) {
        return Response.ok(new CartService().addToCart(productId, qty, request)).build();
    }

    @Path("/remove/{cartId}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response removeItem(@PathParam("cartId") int cartId, @Context HttpServletRequest request) {
        return Response.ok(new CartService().removeCartItem(cartId, request)).build();
    }

    @Path("/update/{cartId}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateItem(
            @PathParam("cartId") int cartId,
            @QueryParam("qty") int qty,
            @Context HttpServletRequest request) {
        return Response.ok(new CartService().updateCartItem(cartId, qty, request)).build();
    }
}
