package dev.nxo26.fastgrant.grant;

import java.util.UUID;

public final class GrantSession {

    private final UUID targetUuid;
    private final String targetName;
    private final String groupName;
    private Long durationSeconds;

    public GrantSession(UUID targetUuid, String targetName, String groupName, Long durationSeconds) {
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.groupName = groupName;
        this.durationSeconds = durationSeconds;
    }

    public UUID getTargetUuid() {
        return this.targetUuid;
    }

    public String getTargetName() {
        return this.targetName;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public Long getDurationSeconds() {
        return this.durationSeconds;
    }

    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
}
