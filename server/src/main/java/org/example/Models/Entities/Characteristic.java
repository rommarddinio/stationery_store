package org.example.Models.Entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.Models.CompositeKeys.CharacteristicId;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table (name = "productcharacteristic")
public class Characteristic {
    @EmbeddedId
    private CharacteristicId id;
}
