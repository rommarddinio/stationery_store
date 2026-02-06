package org.example.Models.Entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table (name = "shopuser")
public class User {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private int shopUserId;
    @ManyToOne
    @JoinColumn(name = "roleid")
    private Role role;
    @ManyToOne
    @JoinColumn(name = "statusid")
    private Status status;
    @Column(name = "login")
    private String login;
    @Column(name = "password")
    private String password;
    @Column(name = "firstname")
    private String firstName;
    @Column (name = "lastname")
    private String lastName;
    @Column(name = "phone")
    private String phone;
    @Column(name = "mail")
    private String mail;
    @Column(name = "amountofransom")
    private Double amountOfRansom;
    @Column(name = "carddetails")
    private String cardDetails;
    @ManyToOne
    @JoinColumn(name = "saleid")
    private Sale sale;


    public User(Role role, Status status, String login, String password, String firstname,
                String lastname, String phone, String mail, Double amountOfRansom, String cardDetails,
                Sale sale) {
        this.role = role;
        this.status = status;
        this.login = login;
        this.password = password;
        this.firstName = firstname;
        this.lastName = lastname;
        this.phone = phone;
        this.mail = mail;
        this.amountOfRansom = amountOfRansom;
        this.cardDetails = cardDetails;
        this.sale = sale;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;

        return Objects.equals(shopUserId, user.getShopUserId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(login, password, mail, phone);
    }
}
