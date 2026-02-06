package org.example.Models.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "characteristic")
public class CharacteristicValue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "characteristicid")
    private int id;
    @Column(name = "value")
    private String value;

    public CharacteristicValue(String value) {
        this.value = value;
    }
}
