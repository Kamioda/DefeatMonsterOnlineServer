package com.kamioda.defeatmonster.model.magic;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class Magic {
    public List<AttackMagic> attack;
    public List<CureMagic> cure;
}
