package com.fmtech.fmcommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserUpdateRequest {

  @NotBlank(message = "Le prénom est obligatoire.")
  @Size(max = 100)
  private String firstName;

  @NotBlank(message = "Le nom est obligatoire.")
  @Size(max = 100)
  private String lastName;

  @Size(max = 30)
  private String phone;

  @NotBlank(message = "L'adresse est obligatoire.")
  @Size(max = 255)
  private String address;

  @NotBlank(message = "La ville est obligatoire.")
  @Size(max = 100)
  private String city;

  @NotBlank(message = "La province est obligatoire.")
  @Size(max = 100)
  private String province;

  @NotBlank(message = "Le code postal est obligatoire.")
  @Pattern(
      regexp = "^[A-Za-z]\\d[A-Za-z][ -]?\\d[A-Za-z]\\d$",
      message = "Le code postal canadien est invalide.")
  private String postalCode;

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
}
