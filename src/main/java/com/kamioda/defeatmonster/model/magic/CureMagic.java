package com.kamioda.defeatmonster.model.magic;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class CureMagic implements HasMp {
    public String name;
    public String id;
    public MPInformation mp;
    public int basepower;
    public String element;
    public EffectInformation effect;
    public boolean range;
    public boolean resurrection;

    @Override
    public MPInformation getMp() {
        return mp;
    }

}
