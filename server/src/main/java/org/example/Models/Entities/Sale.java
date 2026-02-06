package org.example.Models.Entities;


import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sale")
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "saleid")
    private int saleId;
    @Column(name = "amountofmoney")
    private Double summary;
    @Column(name = "percent")
    private int percent;

    public Sale(double summary, int percent) {
        this.summary = summary;
        this.percent = percent;
    }
}
