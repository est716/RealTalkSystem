package com.example.demo;

import java.time.Clock;
import com.example.demo.databaseconfig.ChatDatabaseFacade;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoleSessionsTest {
    @Test
    void refreshReplacesConnectionAndLateDisconnectCannotEndNewSession() {
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(Instant.EPOCH);
        RoleSessions roles = new RoleSessions(clock, mock(ChatDatabaseFacade.class));
        var user = roles.create("guest");
        assertNotEquals(user.uuid(), roles.create("guest").uuid());
        assertThrows(ResponseStatusException.class, () -> roles.authenticate("Bearer " + user.uuid()));
        String header = "Bearer " + user.token();
        roles.connect(header, "old");
        roles.connect(header, "new");
        roles.disconnect("old");
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(90));
        assertEquals(user.uuid(), roles.sender("new").uuid());
        assertThrows(ResponseStatusException.class, () -> roles.sender("old"));
        roles.disconnect("new");
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(149));
        roles.connect(header, "refresh");
        roles.disconnect("refresh");
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(209));
        assertThrows(ResponseStatusException.class, () -> roles.authenticate(header));
    }
}
