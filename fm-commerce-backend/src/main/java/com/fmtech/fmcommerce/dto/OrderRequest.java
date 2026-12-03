package com.fmtech.fmcommerce.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class OrderRequest {

    @NotBlank(message = "Le prénom est obligatoire.")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire.")
    private String lastName;

    @NotBlank(message = "L'adresse courriel est obligatoire.")
    @Email(message = "L'adresse courriel est invalide.")
    private String email;

    @NotBlank(message = "Le téléphone est obligatoire.")
    private String phone;

    @NotBlank(message = "L'adresse est obligatoire.")
    private String address;

    @NotBlank(message = "La ville est obligatoire.")
    private String city;

    @NotBlank(message = "La province est obligatoire.")
    private String province;

    @NotBlank(message = "Le code postal est obligatoire.")
    @Pattern(
        regexp = "^[A-Za-z]\\d[A-Za-z][ -]?\\d[A-Za-z]\\d$",
        message = "Le code postal canadien est invalide."
    )
    private String postalCode;

    @NotEmpty(message = "La commande doit contenir au moins un produit.")
    @Valid
    private List<OrderItemRequest> items;

    public OrderRequest() {
    }

    public String getFirstName() { return firstName; }
public void setFirstName(String firstName) { this.firstName = firstName; }

public String getLastName() { return lastName; }
public void setLastName(String lastName) { this.lastName = lastName; }

public String getEmail() { return email; }
public void setEmail(String email) { this.email = email; }

public String getPhone() { return phone; }
public void setPhone(String phone) { this.phone = phone; }

public String getAddress() { return address; }
public void setAddress(String address) { this.address = address; }

public String getCity() { return city; }
public void setCity(String city) { this.city = city; }

public String getProvince() { return province; }
public void setProvince(String province) { this.province = province; }

public String getPostalCode() { return postalCode; }
public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

public List<OrderItemRequest> getItems() { return items; }
public void setItems(List<OrderItemRequest> items) { this.items = items; }
}