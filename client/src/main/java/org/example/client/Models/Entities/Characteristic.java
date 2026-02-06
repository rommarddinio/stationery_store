package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Models.CompositeKeys.CharacteristicId;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Characteristic implements Serializable {
    private CharacteristicId id;

    @Override
    public String toString() {
        return id.getType().getValue() + ": " + id.getValue().getValue() + "\n";
    }
}
