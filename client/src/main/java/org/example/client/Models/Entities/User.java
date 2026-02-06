package org.example.client.Models.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User implements Serializable, Cloneable {
    private Integer shopUserId;
    private Role role;
    private Status status;
    private String login;
    private String password;
    private String firstName;
    private String lastName;
    private String phone;
    private String mail;
    private Double amountOfRansom;
    private String cardDetails;
    private Sale sale;

    @Override
    public User clone() {
        try {
            return (User) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
