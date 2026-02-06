package org.example.Models.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "fabric")
public class Fabric {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fabricid")
    private int id;
    @Column(name = "fabricname")
    private String name;
    public Fabric(String value) {
        this.name = value;
    }
    @Override
    public String toString() {
        return name;
    }
}
