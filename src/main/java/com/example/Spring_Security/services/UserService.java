package com.example.Spring_Security.services;

import java.util.List;
import java.util.Optional;

import com.example.Spring_Security.dto.request.UserDtoRequest;
import com.example.Spring_Security.dto.response.ApiResponse;
import com.example.Spring_Security.dto.response.UserResponseDto;
import com.example.Spring_Security.entities.User;

public interface UserService {

    //create
	ApiResponse<UserResponseDto> createUser(UserDtoRequest userDto);


    //update
	ApiResponse<UserResponseDto> updateUser(UserDtoRequest userDto, Long id);

	ApiResponse<UserResponseDto> updateUserPassword(UserDtoRequest userDto,String email);

    //delete

    ApiResponse<Void> deleteUser(Long userId);


    //get all users
    ApiResponse<List<UserResponseDto>> getAllUser(int pageNumber, int pageSize, String sortBy, String sortDir);

    //get single user by id
    ApiResponse<UserResponseDto> getUserById(Long userId);

    //get  single user by email
    ApiResponse<UserResponseDto> getUserByEmail(String email);

    //search user
    ApiResponse<List<UserResponseDto>> searchUser(String keyword);

    //other user specific features
    Optional<User> findUserByEmailOptional(String email);

}
