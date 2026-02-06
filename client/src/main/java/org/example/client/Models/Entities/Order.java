package org.example.client.Models.Entities;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Order implements Serializable {
    private Integer id;
    private User user;
    private LocalDate orderDate;
    private Double amountOfMoney;
    private List<ProductOrder> productOrderList;
}
