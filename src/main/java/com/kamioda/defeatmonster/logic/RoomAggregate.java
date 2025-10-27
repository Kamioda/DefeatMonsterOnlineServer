package com.kamioda.defeatmonster.logic;

import com.kamioda.defeatmonster.enumeration.GameMode;
import com.kamioda.defeatmonster.model.Room;
import com.kamioda.defeatmonster.model.RoomMember;

import java.util.*;

public class RoomAggregate {
    public static final int ALLY_CAPACITY_PVE = 4;
    public static final int ALLY_CAPACITY_PVP = 6;

    private final Room room;

    public RoomAggregate(Room room) {
        this.room = room;
    }

    public int allyCapacity() {
        return room.getGameMode() == GameMode.PVP ? ALLY_CAPACITY_PVP : ALLY_CAPACITY_PVE;
    }

    public List<RoomMember> allies() {
        return room.getMembers().stream()
                .filter(m -> m.isHost() || m.isPlayer() || m.isNpc())
                .toList();
    }

    public boolean hasEnemy() {
        return room.getMembers().stream().anyMatch(RoomMember::isEnemy);
    }

    public boolean isFullAllies() {
        return allies().size() >= allyCapacity();
    }

    public boolean containsNpc(String npcId) {
        return room.getMembers().stream()
                .anyMatch(m -> m.isNpc() && Objects.equals(m.getPlayerInfo().getId(), npcId));
    }

    public boolean containsUser(String userId) {
        return room.getMembers().stream()
                .anyMatch(m -> Objects.equals(m.getPlayerInfo().getId(), userId));
    }

    public OptionalInt medianLevelOfAllies() {
        var levels = allies().stream()
                .map(m -> m.getPlayerInfo().getCharacter())
                .filter(Objects::nonNull)
                .map(ch -> ch.level) // Character は既存そのまま（publicフィールド）
                .sorted()
                .toList();
        if (levels.isEmpty() || levels.size() != allies().size())
            return OptionalInt.empty();
        int n = levels.size();
        int med = (n % 2 == 1) ? levels.get(n / 2)
                : (levels.get(n / 2 - 1) + levels.get(n / 2)) / 2;
        return OptionalInt.of(med);
    }
}
