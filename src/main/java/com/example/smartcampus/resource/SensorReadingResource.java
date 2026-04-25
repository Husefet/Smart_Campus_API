package com.example.smartcampus.resource;

import com.example.smartcampus.exception.ResourceNotFoundException;
import com.example.smartcampus.exception.SensorUnavailableException;
import com.example.smartcampus.model.Sensor;
import com.example.smartcampus.model.SensorReading;
import com.example.smartcampus.repository.SmartCampusRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {
    private final String sensorId;
    private final Map<String, Sensor> sensors = SmartCampusRepository.getSensors();
    private final Map<String, List<SensorReading>> readings = SmartCampusRepository.getReadings();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public List<SensorReading> getReadings() {
        ensureSensorExists();
        return new ArrayList<>(readings.getOrDefault(sensorId, new ArrayList<>()));
    }

    @POST
    public Response addReading(SensorReading reading) {
        if (reading == null || reading.getId() == null || reading.getId().isBlank()) {
            throw new BadRequestException("Reading id is required.");
        }
        Sensor sensor = ensureSensorExists();
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor is unavailable and cannot accept new readings.");
        }
        readings.computeIfAbsent(sensorId, key -> new CopyOnWriteArrayList<>()).add(reading);
        sensor.setCurrentValue(reading.getValue());
        return Response.status(Response.Status.CREATED).entity(reading).build();
    }

    private Sensor ensureSensorExists() {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor not found: " + sensorId);
        }
        return sensor;
    }
}
