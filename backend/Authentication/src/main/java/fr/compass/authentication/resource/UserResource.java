package fr.compass.authentication.resource;

import fr.compass.authentication.dto.*;
import fr.compass.authentication.service.UserService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    UserService userService;

    @POST
    @Path("/register")
    public Response register(RegisterRequest request) {
        return Response.status(201).entity(userService.register(request)).build();
    }

    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        return Response.ok(userService.login(request)).build();
    }

    @GET
    @Path("/{uid}")
    public UserResponse getUser(@PathParam("uid") String uid) {
        return userService.getUser(uid);
    }

    @PUT
    @Path("/{uid}")
    @SecurityRequirement(name = "BearerAuth")
    public UserResponse update(@PathParam("uid") String uid, UpdateRequest request) {
        return userService.update(uid, request);
    }

    @DELETE
    @Path("/{uid}")
    @SecurityRequirement(name = "BearerAuth")
    public Response delete(@PathParam("uid") String uid) {
        userService.delete(uid);
        return Response.noContent().build();
    }
}