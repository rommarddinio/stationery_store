package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Fabric implements Serializable {
    private int id;
    private String name;
    public Fabric(String value) {
        this.name = value;
    }
    @Override
    public String toString() {
        return name;
    }
}
