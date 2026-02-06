package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@NoArgsConstructor
@Setter
@Getter
@AllArgsConstructor
public class Category implements Serializable {
    private int id;
    private String value;

    public Category(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
