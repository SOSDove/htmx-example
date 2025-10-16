package org.acme;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws/notifications")
@ApplicationScoped
public class NotificationWebSocket {

    @Inject
    Template notification;

    private static final Set<Session> sessions = ConcurrentHashMap.newKeySet();

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        System.out.println("WebSocket session opened: " + session.getId());
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        System.out.println("WebSocket session closed: " + session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        sessions.remove(session);
        System.err.println("WebSocket error: " + throwable.getMessage());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        // Handle incoming messages if needed
        System.out.println("Received message: " + message);
    }

    public static void broadcastNotification(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String notificationHtml = String.format(
            "<div class=\"p-3 bg-blue-50 border-l-4 border-blue-400 rounded-r-lg animate-slide-in\" hx-swap-oob=\"true\">" +
            "<p class=\"text-sm text-blue-800\">[%s] %s</p>" +
            "</div>", timestamp, message
        );

        // Send to all connected sessions
        sessions.forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(notificationHtml);
                } catch (Exception e) {
                    System.err.println("Error sending notification: " + e.getMessage());
                }
            }
        });
    }

    public static void broadcastTodoUpdate(String todoText, boolean completed) {
        String action = completed ? "completed" : "uncompleted";
        String message = String.format("Todo %s: %s", action, todoText);
        broadcastNotification(message);
    }

    public static void broadcastTodoAdded(String todoText) {
        String message = String.format("Todo added: %s", todoText);
        broadcastNotification(message);
    }

    public static void broadcastTodoDeleted(String todoText) {
        String message = String.format("Todo deleted: %s", todoText);
        broadcastNotification(message);
    }

    public static int getConnectedSessions() {
        return sessions.size();
    }
}
