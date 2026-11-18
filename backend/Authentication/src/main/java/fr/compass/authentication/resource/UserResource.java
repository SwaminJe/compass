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

    @POST
    @Path("/anonymous")
    public Response createAnonymous() {
        return Response.status(201).entity(userService.createAnonymous()).build();
    }

    @POST
    @Path("/refresh")
    public Response refresh(RefreshRequest request) {
        return Response.ok(userService.refresh(request)).build();
    }

    @POST
    @Path("/reset-password")
    public Response resetPassword(ResetPasswordRequest request) {
        userService.sendPasswordReset(request);
        return Response.noContent().build();
    }

    @POST
    @Path("/convert")
    @SecurityRequirement(name = "BearerAuth")
    public Response convertAnonymous(@HeaderParam("Authorization") String authHeader, RegisterRequest request) {
        return Response.ok(userService.convertAnonymous(authHeader, request)).build();
    }

    @GET
    @Path("/me")
    @SecurityRequirement(name = "BearerAuth")
    public UserResponse getMe(@HeaderParam("Authorization") String authHeader) {
        return userService.getMe(authHeader);
    }

    @PUT
    @Path("/me")
    @SecurityRequirement(name = "BearerAuth")
    public UserResponse update(@HeaderParam("Authorization") String authHeader, UpdateRequest request) {
        return userService.update(authHeader, request);
    }

    @DELETE
    @Path("/me")
    @SecurityRequirement(name = "BearerAuth")
    public Response delete(@HeaderParam("Authorization") String authHeader) {
        userService.delete(authHeader);
        return Response.noContent().build();
    }

    @GET
    @Path("/banned")
    @SecurityRequirement(name = "BearerAuth")
    public Response getBannedUsers(@HeaderParam("Authorization") String authHeader) {
        return Response.ok(userService.getBannedUsers(authHeader)).build();
    }

    @PATCH
    @Path("/{uid}/ban")
    @SecurityRequirement(name = "BearerAuth")
    public Response ban(@HeaderParam("Authorization") String authHeader, @PathParam("uid") String uid) {
        return Response.ok(userService.ban(authHeader, uid)).build();
    }

    @PATCH
    @Path("/{uid}/unban")
    @SecurityRequirement(name = "BearerAuth")
    public Response unban(@HeaderParam("Authorization") String authHeader, @PathParam("uid") String uid) {
        return Response.ok(userService.unban(authHeader, uid)).build();
    }
}