package com.example.smartcampus;

import com.example.smartcampus.filter.ApiLoggingFilter;
import com.example.smartcampus.mapper.BadRequestExceptionMapper;
import com.example.smartcampus.mapper.GlobalExceptionMapper;
import com.example.smartcampus.mapper.LinkedResourceNotFoundExceptionMapper;
import com.example.smartcampus.mapper.ResourceNotFoundExceptionMapper;
import com.example.smartcampus.mapper.RoomNotEmptyExceptionMapper;
import com.example.smartcampus.mapper.SensorUnavailableExceptionMapper;
import com.example.smartcampus.mapper.WebApplicationExceptionMapper;
import com.example.smartcampus.resource.DiscoveryResource;
import com.example.smartcampus.resource.RoomResource;
import com.example.smartcampus.resource.SensorResource;
import org.glassfish.jersey.server.ResourceConfig;

import jakarta.ws.rs.ApplicationPath;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends ResourceConfig {
    public SmartCampusApplication() {
        register(DiscoveryResource.class);
        register(RoomResource.class);
        register(SensorResource.class);

        register(RoomNotEmptyExceptionMapper.class);
        register(LinkedResourceNotFoundExceptionMapper.class);
        register(SensorUnavailableExceptionMapper.class);
        register(ResourceNotFoundExceptionMapper.class);
        register(BadRequestExceptionMapper.class);
        register(WebApplicationExceptionMapper.class);
        register(GlobalExceptionMapper.class);

        register(ApiLoggingFilter.class);
    }
}
