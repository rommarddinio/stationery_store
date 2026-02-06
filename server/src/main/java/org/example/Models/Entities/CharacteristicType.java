package org.example.Models.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "type")
public class CharacteristicType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "typeid")
    private int id;
    @Column(name = "value")
    private String value;

    public CharacteristicType(String value) {
        this.value = value;
    }
}
