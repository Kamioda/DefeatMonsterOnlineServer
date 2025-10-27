package com.kamioda.defeatmonster.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RoomIDGenerator {
    private static List<String> usedIDs = new ArrayList<>();

    public static String generateID() {
        UUID uuid = UUID.randomUUID();
        String id = uuid.toString();
        if (usedIDs.contains(id)) {
            return generateID();
        }
        usedIDs.add(id);
        return id;
    }
}
