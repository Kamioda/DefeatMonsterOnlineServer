package com.kamioda.defeatmonster.logic;

import com.google.gson.Gson;
import com.kamioda.defeatmonster.io.File;
import com.kamioda.defeatmonster.model.CharacterRecord;
import com.kamioda.defeatmonster.model.Parameter;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class CharacterCatalog {
    private static final int LV_MIN = 1, LV_MAX = 100;
    private final Map<String, CharacterRecord> map = new HashMap<>();

    public CharacterCatalog(Path folder) throws IOException {
        Gson gson = new Gson();
        try (var s = Files.list(folder)) {
            s.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                    .forEach(p -> {
                        try {
                            var rec = gson.fromJson(File.readAllText(p), CharacterRecord.class);
                            if (rec == null || rec.params == null)
                                throw new ValidationException("params null");
                            String id = p.getFileName().toString()
                                    .replaceFirst("(?i)\\.json$", "");
                            validateOrThrow(id, rec, p);
                            map.put(id, rec); // OKのみ採用
                        } catch (ValidationException ve) {
                            ve.printStackTrace(); // 警告してスキップ
                        } catch (Exception e) {
                            System.err.println("Load error: " + p);
                            e.printStackTrace();
                        }
                    });
        }
    }

    public CharacterRecord get(String id) {
        return map.get(id);
    }

    public Set<String> ids() {
        return map.keySet();
    }

    private void validateOrThrow(String id, CharacterRecord rec, Path src)
            throws ValidationException {
        List<String> errs = new ArrayList<>();
        boolean[] seen = new boolean[LV_MAX + 1];

        for (Parameter p : rec.params) {
            if (p == null) {
                errs.add("null param");
                continue;
            }
            if (p.level < LV_MIN || p.level > LV_MAX)
                errs.add("level out: " + p.level);
            else if (seen[p.level])
                errs.add("dup level: " + p.level);
            else
                seen[p.level] = true;

            if (p.level < 0 || p.exp < 0 || p.mp < 0)
                errs.add("negative at lv=" + p.level);
        }
        List<Integer> missing = new ArrayList<>();
        for (int lv = LV_MIN; lv <= LV_MAX; lv++)
            if (!seen[lv])
                missing.add(lv);
        if (!missing.isEmpty())
            errs.add("missing levels " + missing);

        var sorted = new ArrayList<>(rec.params);
        sorted.sort(Comparator.comparingInt(a -> a.level));
        Integer prevExp = null, prevLv = null;
        for (Parameter p : sorted) {
            if (prevExp != null && p.exp <= prevExp) {
                errs.add("exp not strictly inc: lv" + prevLv + "(" + prevExp + ") -> "
                        + p.level + "(" + p.exp + ")");
                break;
            }
            prevExp = p.exp;
            prevLv = p.level;
        }
        if (!errs.isEmpty())
            throw new ValidationException("[" + id + " | " + src + "] " + String.join("; ", errs));
    }
}
