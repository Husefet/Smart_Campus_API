package com.example.smartcampus.resource;

import com.example.smartcampus.exception.ResourceNotFoundException;
import com.example.smartcampus.exception.RoomNotEmptyException;
import com.example.smartcampus.model.Room;
import com.example.smartcampus.model.Sensor;
import com.example.smartcampus.repository.SmartCampusRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {
    private final Map<String, Room> rooms = SmartCampusRepository.getRooms();
    private final Map<String, Sensor> sensors = SmartCampusRepository.getSensors();

    @GET
    public List<Room> getRooms() {
        return new ArrayList<>(rooms.values());
    }

    @POST
    public Response createRoom(Room room, @jakarta.ws.rs.core.Context UriInfo uriInfo) {
        if (room == null || room.getId() == null || room.getId().isBlank()) {
            throw new BadRequestException("Room id is required.");
        }
        if (room.getName() == null || room.getName().isBlank()) {
            throw new BadRequestException("Room name is required.");
        }
        if (room.getCapacity() <= 0) {
            throw new BadRequestException("Room capacity must be greater than zero.");
        }
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }
        rooms.put(room.getId(), room);
        URI location = UriBuilder.fromUri(uriInfo.getAbsolutePath()).path(room.getId()).build();
        return Response.created(location).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Room getRoomById(@PathParam("roomId") String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            throw new ResourceNotFoundException("Room not found: " + roomId);
        }
        return room;
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            throw new ResourceNotFoundException("Room not found: " + roomId);
        }
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            boolean hasActiveSensor = room.getSensorIds().stream()
                    .map(sensors::get)
                    .filter(sensor -> sensor != null && roomId.equals(sensor.getRoomId()))
                    .anyMatch(sensor -> "ACTIVE".equalsIgnoreCase(sensor.getStatus()));
            if (hasActiveSensor) {
                throw new RoomNotEmptyException("Room is currently occupied by active sensors.");
            }
        }
        rooms.remove(roomId);
        return Response.noContent().build();
    }
}
