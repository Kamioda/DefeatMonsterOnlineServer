package com.kamioda.defeatmonster.model;

import com.kamioda.defeatmonster.enumeration.GameMode;

/** 一覧/外部公開用の読み取りDTO（不変） */
public record RoomInformation(
        String id,
        String name,
        GameMode gameMode,
        String host
) {}
