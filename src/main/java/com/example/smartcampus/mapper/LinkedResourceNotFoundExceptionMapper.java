package com.example.smartcampus.mapper;

import com.example.smartcampus.exception.ErrorResponse;
import com.example.smartcampus.exception.LinkedResourceNotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        ErrorResponse error = new ErrorResponse(exception.getMessage(), 422, uriInfo.getPath());
        return Response.status(422).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
