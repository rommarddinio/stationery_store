package org.example.Models.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@NoArgsConstructor
@Setter
@Getter
@AllArgsConstructor
@Entity
@Table (name = "category")
public class Category{
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column(name = "categoryid")
    private int id;
    @Column (name = "value")
    private String value;

    public Category(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
