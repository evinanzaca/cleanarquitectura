package com.example.controller;

import com.example.DOTs.ProductRequest;
import com.example.DOTs.ProductResponse;
import com.example.domain.entities.Product;
import com.example.infrastructure.repositories.ProductService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;


@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class ProductController {


    @Inject
    ProductService service;


    @POST
    @Transactional
    public Response create(ProductRequest req, @Context UriInfo uriInfo) {
        Product created = service.create(req.name, req.price, req.stock);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
        return Response.created(location).entity(toResponse(created)).build();
    }


    @GET
    public List<ProductResponse> list() {
        return service.list().stream().map(this::toResponse).collect(Collectors.toList());
    }


    @GET
    @Path("/{id}")
    public ProductResponse get(@PathParam("id") Long id) {
        return toResponse(service.get(id));
    }


    @PUT
    @Path("/{id}")
    @Transactional
    public ProductResponse update(@PathParam("id") Long id, ProductRequest req) {
        return toResponse(service.update(id, req.name, req.price, req.stock));
    }


    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }


    private ProductResponse toResponse(Product p) {
        ProductResponse dto = new ProductResponse();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setPrice(p.getPrice());
        dto.setStock(p.getStock());
        return dto;
    }
}