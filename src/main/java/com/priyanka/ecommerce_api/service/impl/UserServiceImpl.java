package com.priyanka.ecommerce_api.service.impl;

import com.priyanka.ecommerce_api.exception.ResourceNotFoundException;
import com.priyanka.ecommerce_api.exception.UnauthorizedException;
import com.priyanka.ecommerce_api.model.User;
import com.priyanka.ecommerce_api.model.UserPrinciple;
import com.priyanka.ecommerce_api.model.dto.response.UserResponse;
import com.priyanka.ecommerce_api.repository.UserRepository;
import com.priyanka.ecommerce_api.service.inf.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream().map(this::mapToUserResponse).collect(Collectors.toList());
    }

    private UserResponse mapToUserResponse(User user){
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

//    private UserResponse mapToUSerResponse(User user){
//        UserResponse userResponse;
//        userResponse = new UserResponse(user.getId(),user.getFirstName(),user.getLastName(),user.getEmail(),user.getRole());
//        return userResponse;
//    }

    @Override
    public UserResponse getUserById(Long id) {
        return mapToUserResponse(userRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("User not found with the id "+ id)));
    }

    @Override
    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(()->new UnauthorizedException("USer not found"));

    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("User not found with email"));
        return new UserPrinciple(user);
    }
}
