package com.bookstore.controller;

import com.bookstore.model.UserSession;
import com.bookstore.service.SessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> credentials) {
        String userId = credentials.get("userId");
        String username = credentials.get("username");

        UserSession session = sessionService.createSession(userId, username);

        Map<String, String> response = new HashMap<>();
        response.put("sessionId", session.getSessionId());
        response.put("message", "Login successful");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestHeader("X-Session-Id") String sessionId) {
        sessionService.invalidateSession(sessionId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Logout successful");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateSession(@RequestHeader("X-Session-Id") String sessionId) {
        UserSession session = sessionService.getSession(sessionId);

        Map<String, Object> response = new HashMap<>();
        if (session != null && session.isActive()) {
            response.put("valid", true);
            response.put("userId", session.getUserId());
            response.put("username", session.getUsername());
        } else {
            response.put("valid", false);
            response.put("message", "Session invalid or expired");
        }

        return ResponseEntity.ok(response);
    }
}