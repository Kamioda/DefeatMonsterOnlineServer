package com.kamioda.defeatmonster.logic;

import com.kamioda.defeatmonster.io.GameConfiguration;
import com.kamioda.defeatmonster.io.MagicTableLoader;
import com.kamioda.defeatmonster.model.Character;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PlayerSelector extends CharacterSelectorBase {
    public PlayerSelector(GameConfiguration cfg) throws IOException {
        super(
                new CharacterCatalog(cfg.playerParameterFolderPath()),
                new MagicTableLoader(cfg.attackMagicFolderPath(), cfg.cureMagicFolderPath()));
    }

    public Character selectByLevel(String playerName, String styleId, int level) {
        var ch = byLevel(styleId, level, 0);
        if (ch != null)
            ch.name = playerName;
        return ch;
    }

    public Character selectByExp(String playerName, String styleId, int exp) {
        var ch = byExp(styleId, exp, 0);
        if (ch != null)
            ch.name = playerName;
        return ch;
    }
}
