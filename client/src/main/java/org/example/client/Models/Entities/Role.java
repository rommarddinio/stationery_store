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
public class Role implements Serializable {
    private int roleId;
    private String value;

    public Role (String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return roleId + " " + value;
    }
}
