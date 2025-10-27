package com.kamioda.defeatmonster.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class PlayerInformation {
    @EqualsAndHashCode.Include
    private String id;
    private String displayName; // 表示名（nullならUIでidをフォールバック）
    private Character character; // 未確定はnull

    public PlayerInformation withCharacter(Character next) {
        return PlayerInformation.builder()
                .id(id).displayName(displayName).character(next).build();
    }
}
