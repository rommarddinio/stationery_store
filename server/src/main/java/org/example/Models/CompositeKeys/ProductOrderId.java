package org.example.Models.CompositeKeys;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;
import org.example.Models.Entities.Order;
import org.example.Models.Entities.Product;

import java.io.Serializable;

@Data
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@Embeddable
public class ProductOrderId {
    @ManyToOne
    @JoinColumn(name = "shoporderid")
    private Order order;
    @ManyToOne
    @JoinColumn(name = "productid")
    private Product product;
}
