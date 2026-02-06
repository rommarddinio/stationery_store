package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Product implements Serializable {
    private Integer productId;
    private Category category;
    private Fabric fabric;
    private String name;
    private Double price;
    private String photoPath;
    private Integer amount;
    private Boolean isDeleted;

    public Product(Category category, Fabric fabric, String name,
                   Double price, String photoPath, Integer amount) {
        this.category = category;
        this.fabric = fabric;
        this.name = name;
        this.price = price;
        this.photoPath = photoPath;
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "Product [productId=" + productId +
                ", category=" + (category != null ? category.getValue() : "N/A") +
                ", fabric=" + (fabric != null ? fabric.getName() : "N/A") +
                ", name=" + name +
                ", price=" + price +
                ", photoPath=" + (photoPath != null ? photoPath : "N/A") +
                ", amount=" + amount;
    }
}
