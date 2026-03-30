package com.shadsluiter.ordersapp.service;

import com.shadsluiter.ordersapp.data.UsersDAO;
import com.shadsluiter.ordersapp.exceptions.InvalidInputException;
import com.shadsluiter.ordersapp.exceptions.ResourceNotFoundException;
import com.shadsluiter.ordersapp.models.UserEntity;
import com.shadsluiter.ordersapp.models.UserModel;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UsersDAO userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UsersDAO userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void save(UserModel userModel) {
        UserEntity userEntity = convertToEntity(userModel);

        // Hash the plaintext password before saving to the database
        userEntity.setPassword(passwordEncoder.encode(userModel.getPassword()));

        userRepository.save(userEntity);
    }

    public UserModel findByLoginName(String loginName) {
        UserEntity userEntity = userRepository.findByLoginName(loginName);
        return convertToModel(userEntity);
    }

    public UserModel findById(String id) {
        Long userId = parseId(id, "user id");
        UserEntity userEntity = userRepository.findById(userId);

        if (userEntity == null) {
            throw new ResourceNotFoundException("User not found with id " + id);
        }

        return convertToModel(userEntity);
    }

    public void deleteById(String id) {
        Long userId = parseId(id, "user id");

        if (userRepository.findById(userId) == null) {
            throw new ResourceNotFoundException("User not found with id " + id);
        }

        userRepository.delete(userId);
    }

    public UserModel convertToModel(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }

        UserModel userModel = new UserModel();
        userModel.setId(String.valueOf(userEntity.getId()));
        userModel.setLoginName(userEntity.getLoginName());

        // Usually you would NOT send password back into a model for display,
        // but keeping your existing structure for now.
        userModel.setPassword(userEntity.getPassword());

        return userModel;
    }

    private UserEntity convertToEntity(UserModel userModel) {
        UserEntity userEntity = new UserEntity();

        if (userModel.getId() != null && !userModel.getId().isBlank()) {
            userEntity.setId(parseId(userModel.getId(), "user id"));
        }

        userEntity.setLoginName(userModel.getLoginName());
        userEntity.setPassword(userModel.getPassword());
        return userEntity;
    }

    private Long parseId(String value, String fieldName) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid " + fieldName + ": " + value);
        }
    }
}