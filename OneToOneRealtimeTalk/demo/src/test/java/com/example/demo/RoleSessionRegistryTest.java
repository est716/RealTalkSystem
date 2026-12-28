package com.example.demo;

import java.time.Clock;
import com.example.demo.databaseconfig.ChatDatabaseFacade;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 以可控制的時鐘驗證角色連線交替與寬限期，不必真的等待逾時。 */
class RoleSessionRegistryTest {
    @Test
    void refreshReplacesConnectionAndLateDisconnectCannotEndNewSession() {
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(Instant.EPOCH);
        RoleSessionRegistry roles = new RoleSessionRegistry(clock, mock(ChatDatabaseFacade.class));
        var user = roles.create("guest");
        assertNotEquals(user.uuid(), roles.create("guest").uuid());
        assertThrows(ResponseStatusException.class, () -> roles.authenticate("Bearer " + user.uuid()));
        String header = "Bearer " + user.token();
        roles.connect(header, "old");
        roles.connect(header, "new");
        // 模擬重新整理後，新連線已建立，舊連線才送達斷線通知。
        roles.disconnect("old");
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(90));
        assertEquals(user.uuid(), roles.sender("new").uuid());
        assertThrows(ResponseStatusException.class, () -> roles.sender("old"));
        roles.disconnect("new");
        // 在第 59 秒重連仍有效，再次斷線後重新計算 60 秒。
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(149));
        roles.connect(header, "refresh");
        roles.disconnect("refresh");
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(209));
        assertThrows(ResponseStatusException.class, () -> roles.authenticate(header));
    }
}
