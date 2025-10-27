package com.kamioda.defeatmonster.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class CharacterRecord {
    public String name;
    public List<String> element;
    public List<Parameter> params;
}
