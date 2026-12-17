package com.fmtech.fmcommerce.service;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.dto.request.UserUpdateRequest;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.OrderException;
import com.fmtech.fmcommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Transactional(readOnly = true)
  public UserResponse getMyProfile(String userEmail) {

    User user =
        userRepository
            .findByEmail(userEmail)
            .orElseThrow(() -> new OrderException("Utilisateur introuvable."));

    return new UserResponse(
        user.getId(),
        user.getFirstName(),
        user.getLastName(),
        user.getEmail(),
        user.getPhone(),
        user.getAddress(),
        user.getCity(),
        user.getProvince(),
        user.getPostalCode());
  }

  @Transactional
  public UserResponse updateMyProfile(String userEmail, UserUpdateRequest request) {

    User user =
        userRepository
            .findByEmail(userEmail)
            .orElseThrow(() -> new OrderException("Utilisateur introuvable."));

    user.setFirstName(request.getFirstName().trim());
    user.setLastName(request.getLastName().trim());
    user.setPhone(request.getPhone());
    user.setAddress(request.getAddress().trim());
    user.setCity(request.getCity().trim());
    user.setProvince(request.getProvince().trim());
    user.setPostalCode(request.getPostalCode().trim().toUpperCase());

    User updatedUser = userRepository.save(user);

    return new UserResponse(
        updatedUser.getId(),
        updatedUser.getFirstName(),
        updatedUser.getLastName(),
        updatedUser.getEmail(),
        updatedUser.getPhone(),
        updatedUser.getAddress(),
        updatedUser.getCity(),
        updatedUser.getProvince(),
        updatedUser.getPostalCode());
  }
}
