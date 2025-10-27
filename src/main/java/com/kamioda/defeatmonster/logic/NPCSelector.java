package com.kamioda.defeatmonster.logic;

import com.kamioda.defeatmonster.io.GameConfiguration;
import com.kamioda.defeatmonster.io.MagicTableLoader;
import com.kamioda.defeatmonster.model.Character;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class NPCSelector extends CharacterSelectorBase {
    public NPCSelector(GameConfiguration cfg) throws IOException {
        super(
                new CharacterCatalog(cfg.npcParameterFolderPath()),
                new MagicTableLoader(cfg.attackMagicFolderPath(), cfg.cureMagicFolderPath()));
    }

    public Character selectByLevel(String id, int level) {
        return byLevel(id, level, 0);
    }

    public Character selectByExp(String id, int exp) {
        return byExp(id, exp, 0);
    }
}
