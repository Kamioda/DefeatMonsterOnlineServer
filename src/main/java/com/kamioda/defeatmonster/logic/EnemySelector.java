package com.kamioda.defeatmonster.logic;

import com.kamioda.defeatmonster.io.GameConfiguration;
import com.kamioda.defeatmonster.io.MagicTableLoader;
import com.kamioda.defeatmonster.model.Character;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class EnemySelector extends CharacterSelectorBase {
    private final Random random;

    public EnemySelector(GameConfiguration cfg, Random random) throws IOException {
        super(
                new CharacterCatalog(cfg.enemyParameterFolderPath()),
                new MagicTableLoader(cfg.attackMagicFolderPath(), cfg.cureMagicFolderPath()));
        this.random = random;
    }

    public Character select(List<Character> allies, int level) {
        if (allies == null || allies.isEmpty())
            return null;
        var ids = new ArrayList<>(catalog.ids());
        if (ids.isEmpty())
            return null;
        return byLevel(random.select(ids), level, 1);
    }
}
