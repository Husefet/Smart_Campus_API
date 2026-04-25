package com.example.smartcampus.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.LinkedHashMap;
import java.util.Map;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    @GET
    public Map<String, Object> getRootDiscovery() {
        return buildDiscovery();
    }

    @GET
    @Path("discovery")
    public Map<String, Object> getDiscovery() {
        return buildDiscovery();
    }

    private Map<String, Object> buildDiscovery() {
        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("rooms", "/api/v1/rooms");
        resources.put("sensors", "/api/v1/sensors");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("apiName", "Smart Campus Sensor & Room Management API");
        response.put("version", "1.0");
        response.put("author", "Huseyin Efe Guzeldag");
        response.put("resources", resources);
        return response;
    }
}
