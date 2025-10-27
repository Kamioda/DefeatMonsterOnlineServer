package com.kamioda.defeatmonster.io;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GameConfiguration {
    @Value("${game.parameter.enemy}")
    private String m_EnemyParameterFolderPath;
    @Value("${game.parameter.npc}")
    private String m_NpcParameterFolderPath;
    @Value("${game.parameter.player}")
    private String m_PlayerParameterFolderPath;
    @Value("${game.magic.attack}")
    private String m_AttackMagicFolderPath;
    @Value("${game.magic.cure}")
    private String m_CureMagicFolderPath;

    public Path attackMagicFolderPath() {
        return Path.of(m_AttackMagicFolderPath);
    }

    public Path cureMagicFolderPath() {
        return Path.of(m_CureMagicFolderPath);
    }

    public Path enemyParameterFolderPath() {
        return Path.of(m_EnemyParameterFolderPath);
    }

    public Path npcParameterFolderPath() {
        return Path.of(m_NpcParameterFolderPath);
    }

    public Path playerParameterFolderPath() {
        return Path.of(m_PlayerParameterFolderPath);
    }
}
