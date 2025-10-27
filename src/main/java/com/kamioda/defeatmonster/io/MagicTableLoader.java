package com.kamioda.defeatmonster.io;

import com.google.gson.Gson;
import com.kamioda.defeatmonster.model.magic.AttackMagic;
import com.kamioda.defeatmonster.model.magic.AttackMagicParser;
import com.kamioda.defeatmonster.model.magic.CureMagic;
import com.kamioda.defeatmonster.model.magic.CureMagicParser;
import com.kamioda.defeatmonster.model.magic.MPInformation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * attack.json / cure.json をそれぞれ専用パーサDTOに読み込み、
 * use < less と非負を厳格検証（1件でも不正なら例外）し、
 * 選択画面用に MP のしきい値で候補を返すローダ。
 */
public class MagicTableLoader {
    private final List<AttackMagic> attacks;
    private final List<CureMagic> cures;

    public MagicTableLoader(Path attackJson, Path cureJson) throws IOException {
        Gson gson = new Gson();

        // JSON -> DTO
        String aText = Files.readString(attackJson);
        String cText = Files.readString(cureJson);

        AttackMagicParser attackDto = gson.fromJson(aText, AttackMagicParser.class);
        CureMagicParser cureDto = gson.fromJson(cText, CureMagicParser.class);

        List<AttackMagic> a = (attackDto != null && attackDto.magics != null)
                ? attackDto.magics
                : List.of();
        List<CureMagic> c = (cureDto != null && cureDto.magics != null)
                ? cureDto.magics
                : List.of();

        // 厳格検証（1つでもNGなら throw）
        validate(a, c);

        this.attacks = List.copyOf(a);
        this.cures = List.copyOf(c);
    }

    private void validate(List<AttackMagic> a, List<CureMagic> c) {
        List<String> errors = new ArrayList<>();

        // 攻撃魔法
        for (int i = 0; i < a.size(); i++) {
            MPInformation mp = (a.get(i) != null) ? a.get(i).mp : null;
            if (mp == null) {
                errors.add("attack#" + i + " mp=null");
                continue;
            }
            if (mp.use < 0)
                errors.add("attack#" + i + " mp.use < 0");
            if (mp.less < 0)
                errors.add("attack#" + i + " mp.less < 0");
            if (!(mp.use < mp.less))
                errors.add("attack#" + i + " use < less を満たさない");
        }

        // 回復魔法
        for (int i = 0; i < c.size(); i++) {
            MPInformation mp = (c.get(i) != null) ? c.get(i).mp : null;
            if (mp == null) {
                errors.add("cure#" + i + " mp=null");
                continue;
            }
            if (mp.use < 0)
                errors.add("cure#" + i + " mp.use < 0");
            if (mp.less < 0)
                errors.add("cure#" + i + " mp.less < 0");
            if (!(mp.use < mp.less))
                errors.add("cure#" + i + " use < less を満たさない");
        }

        if (!errors.isEmpty()) {
            throw new IllegalStateException("Magic table invalid: " + String.join("; ", errors));
        }
    }

    /** 選択画面仕様：less <= borderMP の魔法のみ候補にする（攻撃） */
    public List<AttackMagic> listUpAttacks(int borderMP) {
        if (attacks.isEmpty())
            return List.of();
        return attacks.stream().filter(m -> m.mp.less <= borderMP).toList();
    }

    /** 選択画面仕様：less <= borderMP の魔法のみ候補にする（回復） */
    public List<CureMagic> listUpCures(int borderMP) {
        if (cures.isEmpty())
            return List.of();
        return cures.stream().filter(m -> m.mp.less <= borderMP).toList();
    }
}
