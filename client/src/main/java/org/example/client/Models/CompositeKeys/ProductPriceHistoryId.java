package org.example.client.Models.CompositeKeys;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Models.Entities.PriceHistory;
import org.example.client.Models.Entities.Product;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductPriceHistoryId implements Serializable {
    private PriceHistory priceHistory;
    private Product product;
}
