package lk.jiat.slsmartfashion.controller.api;

import com.google.gson.JsonObject;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import lk.jiat.slsmartfashion.annotation.IsAdmin;
import lk.jiat.slsmartfashion.dto.ProductDTO;
import lk.jiat.slsmartfashion.entity.Product;
import lk.jiat.slsmartfashion.service.FileUploadService;
import lk.jiat.slsmartfashion.service.ProductService;
import lk.jiat.slsmartfashion.util.AppUtil;
import org.glassfish.jersey.media.multipart.ContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Path("/products")
public class ProductController {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getHomeProducts(@QueryParam("page") @DefaultValue("0") int page) {
        return Response.ok(new ProductService().getHomeProducts(page)).build();
    }

    @Path("/new-arrivals")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getNewArrivals() {
        return Response.ok(new ProductService().getNewArrivals()).build();
    }

    @Path("/filter-data")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFilterData() {
        return Response.ok(new ProductService().getFilterData()).build();
    }

    @Path("/search")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response basicSearch(@QueryParam("q") @DefaultValue("") String keyword) {
        return Response.ok(new ProductService().basicSearch(keyword)).build();
    }

    @Path("/advanced-search")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response advancedSearch(String json) {
        JsonObject req = AppUtil.GSON.fromJson(json, JsonObject.class);
        return Response.ok(new ProductService().advancedSearch(req)).build();
    }

    @Path("/{id}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getProduct(@PathParam("id") int id) {
        return Response.ok(new ProductService().getSingleProduct(id)).build();
    }

    @IsAdmin
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addProduct(
            @FormDataParam("product") String productJson,
            @FormDataParam("images[]") FormDataBodyPart imagesPart,
            @Context HttpServletRequest request,
            @Context ServletContext ctx) {

        ProductDTO dto = AppUtil.GSON.fromJson(productJson, ProductDTO.class);
        String result = new ProductService().addProduct(dto, request);
        JsonObject res = AppUtil.GSON.fromJson(result, JsonObject.class);

        if (res.get("status").getAsBoolean() && imagesPart != null) {
            int productId = res.get("productId").getAsInt();
            FileUploadService fus = new FileUploadService(ctx);
            List<String> urls = new ArrayList<>();

            imagesPart.getParent().getBodyParts().forEach(part -> {
                ContentDisposition cd = part.getContentDisposition();
                String filename = cd.getFileName();
                if (filename != null && !filename.isBlank()) {
                    try {
                        InputStream is = part.getEntityAs(InputStream.class);
                        FileUploadService.FileItem item = fus.uploadFile("product/" + productId, is, cd);
                        urls.add(item.getFullUrl());
                    } catch (Exception e) {
                        System.err.println("Failed to upload image: " + filename + " - " + e.getMessage());
                    }
                }
            });
            if (!urls.isEmpty()) {
                new ProductService().updateProductImages(productId, urls);
            }
        }
        return Response.ok(AppUtil.GSON.toJson(res)).build();
    }

    @IsAdmin
    @Path("/{id}/images")
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadImages(
            @PathParam("id") int productId,
            @FormDataParam("images[]") FormDataBodyPart imagesPart,
            @Context ServletContext ctx) {

        FileUploadService fus = new FileUploadService(ctx);
        List<String> urls = new ArrayList<>();
        if (imagesPart != null) {
            imagesPart.getParent().getBodyParts().forEach(part -> {
                ContentDisposition cd = part.getContentDisposition();
                String filename = cd.getFileName();
                if (filename != null && !filename.isBlank()) {
                    try {
                        InputStream is = part.getEntityAs(InputStream.class);
                        FileUploadService.FileItem item = fus.uploadFile("product/" + productId, is, cd);
                        urls.add(item.getFullUrl());
                    } catch (Exception e) {
                        System.err.println("Failed to upload image: " + filename + " - " + e.getMessage());
                    }
                }
            });
        }
        return Response.ok(new ProductService().updateProductImages(productId, urls)).build();
    }

    @IsAdmin
    @Path("/{id}/images/{index}")
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteImage(@PathParam("id") int productId, @PathParam("index") int index) {
        return Response.ok(new ProductService().deleteProductImage(productId, index)).build();
    }

    @IsAdmin
    @Path("/all")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllAdmin() {
        return Response.ok(new ProductService().getAllProductsAdmin()).build();
    }

    @IsAdmin
    @Path("/{id}")
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteProduct(@PathParam("id") int id, @Context HttpServletRequest request) {
        return Response.ok(new ProductService().deleteProduct(id, request)).build();
    }
}
