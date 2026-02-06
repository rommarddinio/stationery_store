package org.example.client.Models.Entities;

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
public class PriceHistory implements Serializable {
    private int priceHistoryId;
    private Product product;
    private Double oldPrice;
    private Double newPrice;
    private LocalDate changeDate;
}
