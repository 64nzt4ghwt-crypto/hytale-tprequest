package com.howlstudio.tprequest;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TpRequestManager {

    private static final long REQUEST_TTL_SECONDS = 60;

    public enum RequestType { TO, HERE } // TPA = go to target, TPHERE = target comes to you

    public record TpRequest(UUID fromUuid, String fromName, UUID toUuid, String toName,
                            RequestType type, Instant sentAt) {
        public boolean isExpired() {
            return Instant.now().getEpochSecond() - sentAt.getEpochSecond() > REQUEST_TTL_SECONDS;
        }
    }

    // toUuid → pending request (one pending request per target at a time)
    private final Map<UUID, TpRequest> pendingRequests = new ConcurrentHashMap<>();

    // Last teleport positions for /back
    private final Map<UUID, com.hypixel.hytale.math.vector.Transform> lastPositions = new ConcurrentHashMap<>();

    public void sendRequest(UUID fromUuid, String fromName, UUID toUuid, String toName, RequestType type) {
        pendingRequests.put(toUuid, new TpRequest(fromUuid, fromName, toUuid, toName, type, Instant.now()));
    }

    public TpRequest getPendingRequest(UUID toUuid) {
        TpRequest req = pendingRequests.get(toUuid);
        if (req != null && req.isExpired()) {
            pendingRequests.remove(toUuid);
            return null;
        }
        return req;
    }

    public TpRequest acceptRequest(UUID toUuid) {
        TpRequest req = pendingRequests.remove(toUuid);
        if (req == null || req.isExpired()) return null;
        return req;
    }

    public boolean denyRequest(UUID toUuid) {
        return pendingRequests.remove(toUuid) != null;
    }

    public void savePosition(UUID uuid, com.hypixel.hytale.math.vector.Transform pos) {
        lastPositions.put(uuid, pos);
    }

    public com.hypixel.hytale.math.vector.Transform getLastPosition(UUID uuid) {
        return lastPositions.get(uuid);
    }

    public void cleanExpired() {
        pendingRequests.entrySet().removeIf(e -> e.getValue().isExpired());
    }
}
