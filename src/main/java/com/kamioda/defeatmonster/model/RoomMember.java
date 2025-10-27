package com.kamioda.defeatmonster.model;

import com.kamioda.defeatmonster.enumeration.UserType;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class RoomMember {
    private PlayerInformation playerInfo;
    private UserType type;

    public boolean isHost()   { return type == UserType.HOST; }
    public boolean isPlayer() { return type == UserType.PLAYER; }
    public boolean isNpc()    { return type == UserType.CHARACTER; }
    public boolean isEnemy()  { return type == UserType.ENEMY; }
}
