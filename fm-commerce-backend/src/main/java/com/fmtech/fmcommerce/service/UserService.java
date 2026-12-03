package com.fmtech.fmcommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.OrderException;
import com.fmtech.fmcommerce.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getMyProfile(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new OrderException("Utilisateur introuvable."));

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
    }
}