package com.kamioda.defeatmonster.logic;

import com.kamioda.defeatmonster.io.MagicTableLoader;
import com.kamioda.defeatmonster.model.Character;
import com.kamioda.defeatmonster.model.CharacterRecord;
import com.kamioda.defeatmonster.model.Parameter;
import com.kamioda.defeatmonster.model.magic.Magic;

import java.util.Comparator;

abstract class CharacterSelectorBase {
    protected final CharacterCatalog catalog;
    protected final MagicTableLoader magicTables;

    protected CharacterSelectorBase(CharacterCatalog c, MagicTableLoader tables) {
        this.catalog = c;
        this.magicTables = tables;
    }

    protected Character byLevel(String id, int level, int judgeLevel) {
        CharacterRecord r = catalog.get(id);
        if (r == null)
            return null;
        Parameter p = r.params.stream().filter(x -> x.level == level).findFirst().orElse(null);
        if (p == null)
            return null;
        int mp = (judgeLevel == 0) ? p.mp
                : r.params.stream().filter(x -> x.level == judgeLevel).findFirst().orElse(p).mp;
        return new Character(r.name, r.element, p,
                new Magic(magicTables.listUpAttacks(mp), magicTables.listUpCures(mp)));
    }

    protected Character byExp(String id, int exp, int judgeLevel) {
        CharacterRecord r = catalog.get(id);
        if (r == null)
            return null;
        Parameter p = r.params.stream().filter(x -> x.exp <= exp)
                .max(Comparator.comparingInt(x -> x.exp)).orElse(null);
        if (p == null)
            return null;
        int mp = (judgeLevel == 0) ? p.mp
                : r.params.stream().filter(x -> x.level == judgeLevel).findFirst().orElse(p).mp;
        return new Character(r.name, r.element, p,
                new Magic(magicTables.listUpAttacks(mp), magicTables.listUpCures(mp)));
    }
}
