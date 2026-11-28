package aar.parking.rest.resource;

import aar.parking.rest.domain.Parking;
import aar.parking.rest.domain.ParkingCreateRequest;
import aar.parking.rest.service.ParkingService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Path("/parkings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ParkingResource {

    private final ParkingService parkingService = ParkingService.getInstance();

    /**
     * Requirement 2: Consultar el catálogo completo (opcionalmente filtrado por zona).
     */
    @GET
    public Response getAllParkings(@QueryParam("zone") String zone) {
        List<Parking> parkings;
        if (zone != null && !zone.trim().isEmpty()) {
            parkings = parkingService.getParkingsByZone(zone.trim());
        } else {
            parkings = parkingService.getAllParkings();
        }
        return Response.ok(parkings).build();
    }

    /**
     * Requirement 2: Consultar la información de un aparcamiento concreto.
     */
    @GET
    @Path("/{id}")
    public Response getParkingById(@PathParam("id") String id) {
        Optional<Parking> parkingOpt = parkingService.getParkingById(id);
        if (parkingOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Parking with id '" + id + "' not found\"}")
                    .build();
        }
        return Response.ok(parkingOpt.get()).build();
    }

    /**
     * Requirement 2: Registrar un aparcamiento indicando su nombre, zona y capacidad total.
     * Inicialmente, todas sus plazas estarán disponibles.
     */
    @POST
    public Response registerParking(ParkingCreateRequest request, @Context UriInfo uriInfo) {
        try {
            Parking created = parkingService.registerParking(request);
            URI location = uriInfo.getAbsolutePathBuilder().path(created.getId()).build();
            return Response.created(location).entity(created).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Internal server error: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Requirement 2: Eliminar un aparcamiento existente.
     */
    @DELETE
    @Path("/{id}")
    public Response deleteParking(@PathParam("id") String id) {
        boolean deleted = parkingService.deleteParking(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Parking with id '" + id + "' not found\"}")
                    .build();
        }
        return Response.noContent().build();
    }
}
