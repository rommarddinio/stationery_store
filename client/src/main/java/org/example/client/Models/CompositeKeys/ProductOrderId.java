package org.example.client.Models.CompositeKeys;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Models.Entities.Order;
import org.example.client.Models.Entities.Product;

import java.io.Serializable;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class ProductOrderId implements Serializable {
    private Order order;
    private Product product;
}
