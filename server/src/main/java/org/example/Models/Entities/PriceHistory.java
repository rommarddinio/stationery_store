package org.example.Models.Entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "pricehistory")
public class PriceHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pricehistoryid")
    private int priceHistoryId;
    @ManyToOne
    @JoinColumn (name = "productid")
    private Product product;
    @Column (name = "oldprice")
    private Double oldPrice;
    @Column (name = "newprice")
    private Double newPrice;
    @Column(name = "changedate")
    private LocalDate changeDate;
}
