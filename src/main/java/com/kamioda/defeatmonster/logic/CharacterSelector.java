package com.kamioda.defeatmonster.logic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.Gson;
import com.kamioda.defeatmonster.io.File;
import com.kamioda.defeatmonster.io.GameConfiguration;
import com.kamioda.defeatmonster.io.MagicTableLoader;
import com.kamioda.defeatmonster.model.Character;
import com.kamioda.defeatmonster.model.CharacterRecord;
import com.kamioda.defeatmonster.model.Parameter;
import com.kamioda.defeatmonster.model.magic.Magic;

public class CharacterSelector {

    @Autowired
    protected static GameConfiguration config;

    private final MagicTableLoader magicLoader; // ← 攻撃・回復兼用
    protected final Map<String, CharacterRecord> characters;

    public CharacterSelector(Path parameterFolderPath) throws IOException {
        this.magicLoader = new MagicTableLoader(
                config.attackMagicFolderPath(),
                config.cureMagicFolderPath());

        this.characters = new HashMap<>();
        Gson gson = new Gson();

        Files.list(parameterFolderPath).forEach(path -> {
            try {
                if (!path.toString().endsWith(".json"))
                    return;
                String jsonText = File.readAllText(path);
                CharacterRecord record = gson.fromJson(jsonText, CharacterRecord.class);
                characters.put(path.getFileName().toString().replace(".json", ""), record);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    protected Character getCharacterByLevel(String characterId, int level, int magicJudgeLevel) {
        CharacterRecord record = characters.get(characterId);
        if (record == null)
            return null;

        Parameter parameter = record.params.stream()
                .filter(p -> p.level == level)
                .findFirst()
                .orElse(null);

        if (parameter == null)
            return null;

        int mp = (magicJudgeLevel == 0)
                ? parameter.mp
                : record.params.stream()
                        .filter(p -> p.level == magicJudgeLevel)
                        .findFirst()
                        .orElse(parameter).mp;

        return new Character(
                record.name,
                record.element,
                parameter,
                new Magic(
                        magicLoader.listUpAttacks(mp),
                        magicLoader.listUpCures(mp)));
    }

    protected Character getCharacterByExp(String characterId, int exp, int magicJudgeLevel) {
        CharacterRecord record = characters.get(characterId);
        if (record == null)
            return null;

        Parameter parameter = record.params.stream()
                .filter(p -> p.exp <= exp)
                .max((p1, p2) -> Integer.compare(p1.exp, p2.exp))
                .orElse(null);

        if (parameter == null)
            return null;

        int mp = (magicJudgeLevel == 0)
                ? parameter.mp
                : record.params.stream()
                        .filter(p -> p.level == magicJudgeLevel)
                        .findFirst()
                        .orElse(parameter).mp;

        return new Character(
                record.name,
                record.element,
                parameter,
                new Magic(
                        magicLoader.listUpAttacks(mp),
                        magicLoader.listUpCures(mp)));
    }
}
