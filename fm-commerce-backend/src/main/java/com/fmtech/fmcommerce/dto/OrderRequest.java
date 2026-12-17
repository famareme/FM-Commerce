package com.fmtech.fmcommerce.dto;

import com.fmtech.fmcommerce.entity.DeliveryMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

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

  private String address;

  private String city;

  private String province;

  private String postalCode;

  @NotNull(message = "Le mode de réception est obligatoire.")
  private DeliveryMethod deliveryMethod;

  @NotEmpty(message = "La commande doit contenir au moins un produit.")
  @Valid
  private List<OrderItemRequest> items;

  public OrderRequest() {}

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public String getProvince() {
    return province;
  }

  public void setProvince(String province) {
    this.province = province;
  }

  public String getPostalCode() {
    return postalCode;
  }

  public void setPostalCode(String postalCode) {
    this.postalCode = postalCode;
  }

  public DeliveryMethod getDeliveryMethod() {
    return deliveryMethod;
  }

  public void setDeliveryMethod(DeliveryMethod deliveryMethod) {
    this.deliveryMethod = deliveryMethod;
  }

  public List<OrderItemRequest> getItems() {
    return items;
  }

  public void setItems(List<OrderItemRequest> items) {
    this.items = items;
  }

  @AssertTrue(message = "Les informations de livraison sont obligatoires et doivent être valides.")
  public boolean isShippingAddressValid() {
    if (deliveryMethod == null) {
      return true;
    }

    if (deliveryMethod == DeliveryMethod.PICKUP) {
      return true;
    }

    return address != null
        && !address.isBlank()
        && city != null
        && !city.isBlank()
        && province != null
        && !province.isBlank()
        && postalCode != null
        && postalCode.matches("^[A-Za-z]\\d[A-Za-z][ -]?\\d[A-Za-z]\\d$");
  }
}
