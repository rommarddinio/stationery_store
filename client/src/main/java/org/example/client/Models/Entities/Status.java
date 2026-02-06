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
public class Status implements Serializable {
    private int statusId;
    private String value;

    public Status (String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
