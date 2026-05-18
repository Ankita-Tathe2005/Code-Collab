package com.collab.collabrunner.websocket;

import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.*;

public class CodeWebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, Set<WebSocketSession>> rooms = new HashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String roomId = getRoomId(session);

        rooms.computeIfAbsent(roomId, k -> new HashSet<>()).add(session);

        System.out.println("User joined room: " + roomId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String roomId = getRoomId(session);

        Set<WebSocketSession> roomSessions = rooms.get(roomId);

        if (roomSessions != null) {
            for (WebSocketSession s : roomSessions) {
                if (s.isOpen() && s != session) { // avoid echo
                    s.sendMessage(message);
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String roomId = getRoomId(session);

        Set<WebSocketSession> roomSessions = rooms.get(roomId);

        if (roomSessions != null) {
            roomSessions.remove(session);
        }
    }

    private String getRoomId(WebSocketSession session) {
        String query = session.getUri().getQuery();

        if (query == null) return "default";

        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length == 2 && pair[0].equals("roomId")) {
                return pair[1];
            }
        }

        return "default";
    }
}