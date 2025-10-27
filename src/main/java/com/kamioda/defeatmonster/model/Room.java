package com.kamioda.defeatmonster.model;

import java.util.List;
import com.kamioda.defeatmonster.enumeration.GameMode;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "password") // パスワードはログに出さない
public class Room {
    private String name;
    private String password;
    private GameMode gameMode;
    private List<RoomMember> members;
}
