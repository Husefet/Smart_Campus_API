package com.example.smartcampus.resource;

import com.example.smartcampus.exception.LinkedResourceNotFoundException;
import com.example.smartcampus.model.Room;
import com.example.smartcampus.model.Sensor;
import com.example.smartcampus.repository.SmartCampusRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {
    private final Map<String, Sensor> sensors = SmartCampusRepository.getSensors();
    private final Map<String, Room> rooms = SmartCampusRepository.getRooms();

    @GET
    public List<Sensor> getSensors(@QueryParam("type") String type) {
        if (type == null || type.isBlank()) {
            return new ArrayList<>(sensors.values());
        }
        String normalizedType = type.toLowerCase(Locale.ROOT);
        return sensors.values()
                .stream()
                .filter(sensor -> sensor.getType() != null && sensor.getType().toLowerCase(Locale.ROOT).equals(normalizedType))
                .collect(Collectors.toList());
    }

    @POST
    public Response createSensor(Sensor sensor, @jakarta.ws.rs.core.Context UriInfo uriInfo) {
        if (sensor == null || sensor.getId() == null || sensor.getId().isBlank()) {
            throw new BadRequestException("Sensor id is required.");
        }
        if (sensor.getType() == null || sensor.getType().isBlank()) {
            throw new BadRequestException("Sensor type is required.");
        }
        if (sensor.getStatus() == null || sensor.getStatus().isBlank()) {
            throw new BadRequestException("Sensor status is required.");
        }
        if (sensor.getRoomId() == null || !rooms.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("The specified room does not exist.");
        }

        sensors.put(sensor.getId(), sensor);
        Room room = rooms.get(sensor.getRoomId());
        if (!room.getSensorIds().contains(sensor.getId())) {
            room.getSensorIds().add(sensor.getId());
        }
        URI location = UriBuilder.fromUri(uriInfo.getAbsolutePath()).path(sensor.getId()).build();
        return Response.created(location).entity(sensor).build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource readings(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}
