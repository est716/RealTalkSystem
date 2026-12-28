package com.example.demo;

import java.time.Clock;
import java.util.ArrayList;
import com.example.demo.databaseconfig.ChatDatabaseFacade;
import com.example.demo.models.User;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoleSessions {
    public record Created(String uuid, String name, String token) {}
    private record Session(User role, String connection, Instant deadline) {}

    private final Clock clock;
    private final ChatDatabaseFacade db;
    private final Map<String, Session> tokens = new HashMap<>();
    private final Map<String, String> connections = new HashMap<>();

    public RoleSessions(Clock clock, ChatDatabaseFacade db) {
        this.db = db;
        this.clock = clock;
    }

    public Created create(String name) {
        if (name == null || name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        User role = new User(UUID.randomUUID().toString(), name);
        String token = UUID.randomUUID().toString();
        db.createUser(role, clock.instant().plusSeconds(120));
        synchronized (this) {
            tokens.put(token, detached(role));
        }
        return new Created(role.uuid(), name, token);
    }

    // Allow a page refresh to reconnect without keeping disconnected roles indefinitely.
    private Session detached(User role) {
        return new Session(role, null, clock.instant().plusSeconds(60));
    }

    public synchronized User authenticate(String header) {
        return require(tokenOf(header)).role();
    }

    private String tokenOf(String header) {
        if (header == null || !header.startsWith("Bearer ")) throw unauthorized();
        return header.substring(7);
    }

    private Session require(String token) {
        Session session = tokens.get(token);
        if (session == null || expired(session)) throw unauthorized();
        return session;
    }

    private boolean expired(Session session) {
        return session.deadline() != null && !clock.instant().isBefore(session.deadline());
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    public synchronized void connect(String header, String id) {
        String token = tokenOf(header);
        Session session = require(token);
        if (connections.containsKey(id)) throw unauthorized();
        connections.remove(session.connection());
        connections.put(id, token);
        tokens.put(token, new Session(session.role(), id, null));
    }

    public synchronized User sender(String id) {
        return require(connections.get(id)).role();
    }

    public synchronized void disconnect(String id) {
        String token = connections.remove(id);
        if (token != null) tokens.put(token, detached(tokens.get(token).role()));
    }

    @Scheduled(fixedDelay = 30000)
    void purge() {
        var live = new ArrayList<String>();
        var gone = new ArrayList<String>();
        synchronized (this) {
            tokens.values().removeIf(session -> {
                boolean expired = expired(session);
                (expired ? gone : live).add(session.role().uuid());
                return expired;
            });
        }
        // Do not hold the session lock during database I/O. TTL also handles process crashes.
        db.maintainUsers(live, gone, clock.instant().plusSeconds(120));
    }
}
