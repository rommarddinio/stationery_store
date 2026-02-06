package org.example.client.Models.CompositeKeys;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Models.Entities.Product;
import org.example.client.Models.Entities.User;

import java.io.Serializable;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class UserProductId implements Serializable {
    private User user;
    private Product product;
}
