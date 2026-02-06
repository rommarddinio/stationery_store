package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CharacteristicValue implements Serializable {
    private int id;
    private String value;

    public CharacteristicValue(String value) {
        this.value = value;
    }
}
