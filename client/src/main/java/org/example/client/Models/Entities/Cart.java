package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Models.CompositeKeys.UserProductId;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
    private UserProductId id;
    private Integer quantity;
}

