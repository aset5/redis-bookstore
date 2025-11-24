package com.bookstore.service;

import com.bookstore.model.UserSession;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class SessionService {

    private static final long SESSION_TIMEOUT = 30; // minutes
    private final RedisService redisService;

    public SessionService(RedisService redisService) {
        this.redisService = redisService;
    }

    public UserSession createSession(String userId, String username) {
        String sessionId = generateSessionId(userId);
        UserSession session = new UserSession(sessionId, userId, username);

        redisService.setValueWithJson(
                getSessionKey(sessionId),
                session,
                SESSION_TIMEOUT,
                TimeUnit.MINUTES
        );

        return session;
    }

    public UserSession getSession(String sessionId) {
        UserSession session = redisService.getValueFromJson(
                getSessionKey(sessionId),
                UserSession.class
        );

        if (session != null && session.isActive()) {
            session.updateActivity();
            redisService.setValueWithJson(
                    getSessionKey(sessionId),
                    session,
                    SESSION_TIMEOUT,
                    TimeUnit.MINUTES
            );
        }

        return session;
    }

    public void invalidateSession(String sessionId) {
        UserSession session = getSession(sessionId);
        if (session != null) {
            session.setActive(false);
            redisService.setValueWithJson(
                    getSessionKey(sessionId),
                    session,
                    1, // Короткое TTL для cleanup
                    TimeUnit.MINUTES
            );
        }
        redisService.deleteValue(getSessionKey(sessionId));
    }

    public boolean isValidSession(String sessionId) {
        UserSession session = getSession(sessionId);
        return session != null && session.isActive();
    }

    private String generateSessionId(String userId) {
        return "session:" + userId + ":" + System.currentTimeMillis();
    }

    private String getSessionKey(String sessionId) {
        return "session:" + sessionId;
    }
}