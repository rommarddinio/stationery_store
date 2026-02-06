package org.example.Models.CompositeKeys;

import jakarta.persistence.*;
import lombok.*;
import org.example.Models.Entities.Product;
import org.example.Models.Entities.User;

import java.io.Serializable;
import java.util.Objects;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@Embeddable
public class UserProductId {
    @ManyToOne
    @JoinColumn(name = "shopuserid")
    private User user;
    @ManyToOne
    @JoinColumn(name = "productid")
    private Product product;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserProductId that = (UserProductId) o;
        return Objects.equals(product, that.product) &&
                Objects.equals(user, that.user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, product);
    }
}
