package com.kamioda.defeatmonster.model;

import java.util.List;

import com.kamioda.defeatmonster.model.magic.Magic;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class Character {
    public String name;
    public List<String> element;
    public int attack;
    public int cleverness;
    public int defense;
    public int exp;
    public int hp;
    public int level;
    public int magicattack;
    public int magicdefense;
    public int magiccure;
    public int mp;
    public int speed;
    public Magic magic;

    public Character(String name, List<String> element, Parameter parameter, Magic magic) {
        this.name = name;
        this.element = element;
        this.attack = parameter.attack;
        this.cleverness = parameter.cleverness;
        this.defense = parameter.defense;
        this.exp = parameter.exp;
        this.hp = parameter.hp;
        this.level = parameter.level;
        this.magicattack = parameter.magicattack;
        this.magicdefense = parameter.magicdefense;
        this.magiccure = parameter.magiccure;
        this.mp = parameter.mp;
        this.speed = parameter.speed;
        this.magic = magic;
    }
}
