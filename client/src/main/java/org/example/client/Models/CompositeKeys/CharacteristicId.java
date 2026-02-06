package org.example.client.Models.CompositeKeys;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Models.Entities.CharacteristicType;
import org.example.client.Models.Entities.CharacteristicValue;
import org.example.client.Models.Entities.Product;

import java.io.Serializable;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class CharacteristicId implements Serializable {
    private CharacteristicType type;
    private CharacteristicValue value;
    private Product product;

    public CharacteristicId(CharacteristicType characteristicType, CharacteristicValue characteristicValue) {
        this.type = characteristicType;
        this.value = characteristicValue;
    }
}