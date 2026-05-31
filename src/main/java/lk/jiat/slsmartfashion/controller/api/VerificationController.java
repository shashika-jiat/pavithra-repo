package lk.jiat.slsmartfashion.controller.api;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.dto.UserDTO;
import lk.jiat.slsmartfashion.service.UserService;
import lk.jiat.slsmartfashion.util.AppUtil;

@Path("/verify")
public class VerificationController {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response verify(String json) {
        UserDTO dto = AppUtil.GSON.fromJson(json, UserDTO.class);
        return Response.ok(new UserService().verifyAccount(dto)).build();
    }
}
