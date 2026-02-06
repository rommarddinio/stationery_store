package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CharacteristicType implements Serializable {
    private int id;
    private String value;

    public CharacteristicType(String value) {
        this.value = value;
    }
}
