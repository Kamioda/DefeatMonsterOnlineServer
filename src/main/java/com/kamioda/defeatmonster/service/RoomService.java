package com.kamioda.defeatmonster.service;

import com.google.gson.Gson;
import com.kamioda.defeatmonster.enumeration.GameMode;
import com.kamioda.defeatmonster.enumeration.UserType;
import com.kamioda.defeatmonster.io.SaveData;
import com.kamioda.defeatmonster.logic.NPCSelector;
import com.kamioda.defeatmonster.logic.EnemySelector;
import com.kamioda.defeatmonster.logic.RoomAggregate;
import com.kamioda.defeatmonster.logic.RoomIDGenerator; // 🔹 修正箇所
import com.kamioda.defeatmonster.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomService {

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final NPCSelector npcSelector;
    private final EnemySelector enemySelector;

    @Value("${game.savedata}")
    private String saveDataDir;

    public RoomService(NPCSelector npcSelector, EnemySelector enemySelector) {
        this.npcSelector = npcSelector;
        this.enemySelector = enemySelector;
    }

    public synchronized String createRoom(PlayerInformation owner, String name,
            String password, GameMode mode) {
        // 🔹 RoomIDGenerator.generateID() を使用
        String id = RoomIDGenerator.generateID();

        Room room = Room.builder()
                .name(name)
                .password(password)
                .gameMode(mode)
                .members(new ArrayList<>())
                .build();

        room.getMembers().add(RoomMember.builder()
                .playerInfo(owner)
                .type(UserType.HOST)
                .build());

        rooms.put(id, room);
        return id;
    }

    public synchronized boolean appendPlayer(String roomId, String password,
            PlayerInformation player) {
        Room room = rooms.get(roomId);
        if (room == null)
            return false;
        if (!Objects.equals(room.getPassword(), password))
            return false;

        RoomAggregate agg = new RoomAggregate(room);
        if (agg.containsUser(player.getId()))
            return false;

        int totalCap = (room.getGameMode() == GameMode.PVP ? 6 : 4);
        if (room.getMembers().size() >= totalCap)
            return false;

        room.getMembers().add(RoomMember.builder()
                .playerInfo(player)
                .type(UserType.PLAYER)
                .build());
        return true;
    }

    public synchronized boolean appendNPC(String actorUserId, String roomId, String npcId) {
        Room room = rooms.get(roomId);
        if (room == null)
            return false;

        boolean isHost = room.getMembers().stream()
                .anyMatch(m -> m.isHost() &&
                        Objects.equals(m.getPlayerInfo().getId(), actorUserId));
        if (!isHost)
            return false;

        RoomAggregate agg = new RoomAggregate(room);
        if (agg.containsNpc(npcId))
            return false;

        long allies = agg.allies().size();
        if (allies >= agg.allyCapacity())
            return false;

        PlayerInformation pi = PlayerInformation.builder()
                .id(npcId)
                .displayName(npcId)
                .character(room.getGameMode() == GameMode.PVP
                        ? npcSelector.selectByLevel(npcId, 70)
                        : null)
                .build();

        room.getMembers().add(RoomMember.builder()
                .playerInfo(pi)
                .type(UserType.CHARACTER)
                .build());
        return true;
    }

    public boolean deadlineForRegistration(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null)
            return false;

        boolean noPlayers = room.getMembers().stream()
                .noneMatch(RoomMember::isPlayer);
        if (room.getGameMode() == GameMode.PVP && noPlayers)
            return false;

        for (RoomMember m : room.getMembers()) {
            if (!m.isNpc())
                continue;
            if (m.getPlayerInfo().getCharacter() != null)
                continue;

            if (noPlayers) {
                // 🔹 シングルプレイ時: ホストのSaveDataから経験値を取得
                String hostId = room.getMembers().stream()
                        .filter(RoomMember::isHost)
                        .map(x -> x.getPlayerInfo().getId())
                        .findFirst()
                        .orElse(null);
                if (hostId == null)
                    return false;

                int exp = 0;
                Path save = Path.of(saveDataDir, hostId + ".json");
                try {
                    if (Files.exists(save)) {
                        SaveData s = new Gson().fromJson(Files.readString(save), SaveData.class);
                        if (s != null && s.exps != null)
                            exp = s.exps.getOrDefault(m.getPlayerInfo().getId(), 0);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }

                var ch = npcSelector.selectByExp(m.getPlayerInfo().getId(), exp);
                m.getPlayerInfo().setCharacter(ch);

            } else {
                // 🔹 マルチプレイ時: プレイヤーとホストの平均レベルを使用
                var lv = room.getMembers().stream()
                        .filter(mm -> mm.isPlayer() || mm.isHost())
                        .map(mm -> mm.getPlayerInfo().getCharacter())
                        .filter(Objects::nonNull)
                        .map(ch -> ch.level)
                        .toList();
                if (lv.isEmpty())
                    return false;

                int avg = (int) Math.round(lv.stream().mapToInt(i -> i).average().orElse(1.0));
                var ch = npcSelector.selectByLevel(m.getPlayerInfo().getId(), avg);
                m.getPlayerInfo().setCharacter(ch);
            }
        }
        return true;
    }

    /** 敵は別枠：味方が満席＆全員確定、敵未配置、PvE限定、レベル=中央値 */
    public synchronized boolean appendEnemy(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null)
            return false;
        if (room.getGameMode() == GameMode.PVP)
            return false;

        RoomAggregate agg = new RoomAggregate(room);
        if (agg.hasEnemy() || !agg.isFullAllies())
            return false;

        var median = agg.medianLevelOfAllies();
        if (median.isEmpty())
            return false;

        var allies = agg.allies().stream()
                .map(a -> a.getPlayerInfo().getCharacter())
                .toList();

        var enemy = enemySelector.select(allies, median.getAsInt());
        if (enemy == null)
            return false;

        room.getMembers().add(RoomMember.builder()
                .playerInfo(PlayerInformation.builder()
                        .id("enemy")
                        .displayName("enemy")
                        .character(enemy)
                        .build())
                .type(UserType.ENEMY)
                .build());
        return true;
    }

    public synchronized Room getRoom(String roomId) {
        return rooms.get(roomId);
    }

    public synchronized List<RoomInformation> getAllRoom() {
        List<RoomInformation> out = new ArrayList<>();
        rooms.forEach((id, r) -> {
            String host = r.getMembers().stream()
                    .filter(RoomMember::isHost)
                    .map(m -> {
                        var pi = m.getPlayerInfo();
                        if (pi.getDisplayName() != null)
                            return pi.getDisplayName();
                        if (pi.getCharacter() != null && pi.getCharacter().name != null)
                            return pi.getCharacter().name;
                        return pi.getId();
                    })
                    .findFirst()
                    .orElse("Unknown");
            out.add(new RoomInformation(id, r.getName(), r.getGameMode(), host));
        });
        return out;
    }
}
