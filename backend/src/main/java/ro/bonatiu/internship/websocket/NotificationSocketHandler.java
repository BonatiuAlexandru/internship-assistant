package ro.bonatiu.internship.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// "Server activ": în loc ca site-ul să întrebe mereu "am notificări noi?",
// clientul deschide o conexiune permanentă (WebSocket), iar serverul îi TRIMITE singur mesajul.
// Clientul se conectează la: ws://localhost:8080/ws/notifications?userId=1
@Slf4j
@Component
public class NotificationSocketHandler extends TextWebSocketHandler {

    // userId -> conexiunile deschise ale acelui utilizator (ex: site + telefon)
    private final Map<Long, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = userIdOf(session);
        if (userId == null) {
            closeQuietly(session);
            return;
        }
        sessions.computeIfAbsent(userId, id -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("WebSocket conectat pentru utilizatorul {}", userId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = userIdOf(session);
        if (userId != null && sessions.containsKey(userId)) {
            sessions.get(userId).remove(session);
        }
    }

    // Apelată de NotificationService când apare o notificare nouă
    public void sendToUser(Long userId, String json) {
        for (WebSocketSession session : sessions.getOrDefault(userId, Set.of())) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(json));
                }
            } catch (IOException e) {
                log.warn("Nu am putut trimite notificarea: {}", e.getMessage());
            }
        }
    }

    private Long userIdOf(WebSocketSession session) {
        if (session.getUri() == null) return null;
        String value = UriComponentsBuilder.fromUri(session.getUri()).build()
                .getQueryParams().getFirst("userId");
        try {
            return value == null ? null : Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            session.close(CloseStatus.BAD_DATA);
        } catch (IOException ignored) {
        }
    }
}
