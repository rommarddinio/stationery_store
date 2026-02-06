package org.example.Models.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.Models.CompositeKeys.ProductOrderId;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "productinshoporder")
public class ProductOrder {
    @EmbeddedId
    private ProductOrderId id;
    @Column(name = "amountofproduct")
    private int amountOfProduct;
}
