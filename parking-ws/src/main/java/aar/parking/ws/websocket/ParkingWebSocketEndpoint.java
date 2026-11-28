package aar.parking.ws.websocket;

import aar.parking.ws.service.ParkingStateManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws/parking")
public class ParkingWebSocketEndpoint {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final ParkingStateManager STATE_MANAGER = ParkingStateManager.getInstance();

    // Mapping: session -> selected zone
    private static final ConcurrentHashMap<Session, String> sessionZones = new ConcurrentHashMap<>();

    // Mapping: zone -> Set of active sessions
    private static final ConcurrentHashMap<String, Set<Session>> zoneSessions = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session) {
        System.out.println("[WebSocket] New connection opened: " + session.getId());
    }

    @OnClose
    public void onClose(Session session) {
        System.out.println("[WebSocket] Connection closed: " + session.getId());
        String zone = sessionZones.remove(session);
        if (zone != null) {
            Set<Session> sessions = zoneSessions.get(zone);
            if (sessions != null) {
                sessions.remove(session);
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("[WebSocket] Error on session " + (session != null ? session.getId() : "null") + ": " + throwable.getMessage());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            JsonNode root = OBJECT_MAPPER.readTree(message);
            String action = root.has("action") ? root.get("action").asText() : "";

            switch (action) {
                case "SELECT_ZONE":
                    handleSelectZone(session, root);
                    break;
                case "TRACK":
                    handleTrack(session, root);
                    break;
                case "UNTRACK":
                    handleUntrack(session, root);
                    break;
                default:
                    sendError(session, "Unknown action: " + action);
            }
        } catch (Exception e) {
            sendError(session, "Invalid message format: " + e.getMessage());
        }
    }

    private void handleSelectZone(Session session, JsonNode root) {
        if (!root.has("zone") || root.get("zone").asText().trim().isEmpty()) {
            sendError(session, "Zone identifier is required");
            return;
        }

        String zone = root.get("zone").asText().trim().toUpperCase();

        // Associate session with zone
        String oldZone = sessionZones.put(session, zone);
        if (oldZone != null) {
            Set<Session> oldSet = zoneSessions.get(oldZone);
            if (oldSet != null) oldSet.remove(session);
        }

        zoneSessions.computeIfAbsent(zone, k -> ConcurrentHashMap.newKeySet()).add(session);
        System.out.println("[WebSocket] Session " + session.getId() + " associated with zone: " + zone);

        // Send immediate current state of the tracking panel for this zone
        sendPayload(session, STATE_MANAGER.getZoneUpdatePayload(zone));
    }

    private void handleTrack(Session session, JsonNode root) {
        String zone = sessionZones.get(session);
        if (zone == null) {
            sendError(session, "You must select a zone before modifying tracking");
            return;
        }

        if (!root.has("parkingId") || root.get("parkingId").asText().trim().isEmpty()) {
            sendError(session, "parkingId is required");
            return;
        }

        String parkingId = root.get("parkingId").asText().trim();
        try {
            STATE_MANAGER.trackParking(zone, parkingId);
            // Broadcast updated state to all connected users in this zone
            broadcastToZone(zone, STATE_MANAGER.getZoneUpdatePayload(zone));
        } catch (IllegalArgumentException e) {
            sendError(session, e.getMessage());
        }
    }

    private void handleUntrack(Session session, JsonNode root) {
        String zone = sessionZones.get(session);
        if (zone == null) {
            sendError(session, "You must select a zone before modifying tracking");
            return;
        }

        if (!root.has("parkingId") || root.get("parkingId").asText().trim().isEmpty()) {
            sendError(session, "parkingId is required");
            return;
        }

        String parkingId = root.get("parkingId").asText().trim();
        STATE_MANAGER.untrackParking(zone, parkingId);
        // Broadcast updated state to all connected users in this zone
        broadcastToZone(zone, STATE_MANAGER.getZoneUpdatePayload(zone));
    }

    public static void broadcastToZone(String zone, Object payload) {
        String normalizedZone = zone.toUpperCase();
        Set<Session> sessions = zoneSessions.get(normalizedZone);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        try {
            String jsonText = OBJECT_MAPPER.writeValueAsString(payload);
            for (Session s : sessions) {
                if (s.isOpen()) {
                    s.getAsyncRemote().sendText(jsonText);
                }
            }
        } catch (Exception e) {
            System.err.println("[WebSocket] Broadcast error to zone " + zone + ": " + e.getMessage());
        }
    }

    public static void broadcastPeriodicUpdates() {
        for (String zone : zoneSessions.keySet()) {
            Set<Session> sessions = zoneSessions.get(zone);
            if (sessions != null && !sessions.isEmpty()) {
                broadcastToZone(zone, STATE_MANAGER.getZoneUpdatePayload(zone));
            }
        }
    }

    private void sendPayload(Session session, Object payload) {
        try {
            if (session.isOpen()) {
                session.getAsyncRemote().sendText(OBJECT_MAPPER.writeValueAsString(payload));
            }
        } catch (Exception e) {
            System.err.println("[WebSocket] Failed to send payload: " + e.getMessage());
        }
    }

    private void sendError(Session session, String errorMessage) {
        try {
            if (session.isOpen()) {
                Map<String, String> err = Map.of("type", "ERROR", "message", errorMessage);
                session.getAsyncRemote().sendText(OBJECT_MAPPER.writeValueAsString(err));
            }
        } catch (Exception e) {
            System.err.println("[WebSocket] Failed to send error: " + e.getMessage());
        }
    }
}
