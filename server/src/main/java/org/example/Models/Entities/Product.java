package org.example.Models.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "productid")
    private int productId;
    @ManyToOne
    @JoinColumn(name = "categoryid")
    private Category category;
    @ManyToOne
    @JoinColumn(name = "fabricid")
    private Fabric fabric;
    @Column(name = "name")
    private String name;
    @Column(name = "price")
    private Double price;
    @Column(name = "photopath")
    private String photoPath;
    @Column(name = "amount")
    private int amount;
    @Column(name = "is_deleted")
    private Boolean isDeleted;

    public Product(Category category, Fabric fabric, String name,
                   double price, String photoPath, int amount) {
        this.category = category;
        this.fabric = fabric;
        this.name = name;
        this.price = price;
        this.photoPath = photoPath;
        this.amount = amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Product product = (Product) o;

        return product.getProductId() == productId;
    }
}
