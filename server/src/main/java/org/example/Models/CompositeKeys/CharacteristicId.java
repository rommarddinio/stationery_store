package org.example.Models.CompositeKeys;

import jakarta.persistence.*;
import lombok.*;
import org.example.Models.Entities.CharacteristicType;
import org.example.Models.Entities.CharacteristicValue;
import org.example.Models.Entities.Product;

import java.io.Serializable;

@Data
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@Embeddable
public class CharacteristicId {
    @ManyToOne
    @JoinColumn(name = "typeid")
    private CharacteristicType type;
    @ManyToOne
    @JoinColumn(name = "characteristicid")
    private CharacteristicValue value;
    @ManyToOne
    @JoinColumn(name = "productid")
    private Product product;

    public CharacteristicId(CharacteristicType characteristicType, CharacteristicValue characteristicValue) {
        this.type = characteristicType;
        this.value = characteristicValue;
    }
}