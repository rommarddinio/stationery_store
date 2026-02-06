package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Sale implements Serializable {
    private int saleId;
    private Double summary;
    private int percent;

    public Sale(double summary, int percent) {
        this.summary = summary;
        this.percent = percent;
    }
}
