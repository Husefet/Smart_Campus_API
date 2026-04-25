package com.example.smartcampus.mapper;

import com.example.smartcampus.exception.ErrorResponse;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException exception) {
        int status = exception.getResponse() == null ? 500 : exception.getResponse().getStatus();
        String message = exception.getMessage() == null || exception.getMessage().isBlank()
                ? "Request could not be processed."
                : exception.getMessage();
        ErrorResponse error = new ErrorResponse(message, status, uriInfo == null ? "" : uriInfo.getPath());
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
