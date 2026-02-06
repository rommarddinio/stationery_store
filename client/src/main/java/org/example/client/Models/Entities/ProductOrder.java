package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Models.CompositeKeys.ProductOrderId;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductOrder implements Serializable {
    private ProductOrderId id;
    private Integer amountOfProduct;
}
