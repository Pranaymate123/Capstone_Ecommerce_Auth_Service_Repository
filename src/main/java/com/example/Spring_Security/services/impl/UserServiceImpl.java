package com.example.Spring_Security.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.Spring_Security.dto.request.UserDtoRequest;
import com.example.Spring_Security.dto.response.ApiResponse;
import com.example.Spring_Security.dto.response.PaginationInfo;
import com.example.Spring_Security.dto.response.UserResponseDto;
import com.example.Spring_Security.entities.Role;
import com.example.Spring_Security.entities.User;
import com.example.Spring_Security.exception.ResourceNotFoundException;
import com.example.Spring_Security.repository.RoleRepository;
import com.example.Spring_Security.repository.UserRepository;
import com.example.Spring_Security.services.UserService;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper mapper;

 
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${normal.role.id}")
    private String normalRoleId;

    @Autowired
    private RoleRepository roleRepository;

    private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);


    @Override
    public ApiResponse<UserResponseDto> createUser(UserDtoRequest userDto) {

        User user = mapper.map(userDto, User.class);
        //generate unique id in string format\
        
        String userId = UUID.randomUUID().toString();
        user.setUserId(userId);
        //encoding password
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
    
       
        //fetch role of normal and set it to user
        Role role = roleRepository.findById(normalRoleId).get();
        user.getRoles().add(role);
        User savedUser = userRepository.save(user);
        //entity -> dto
        UserResponseDto responseDto = mapper.map(savedUser, UserResponseDto.class);
        return ApiResponse.success(responseDto,"User Registered SuccessFully");
    }


    @Override
    public ApiResponse<UserResponseDto> updateUser(UserDtoRequest userDto, Long id) {

        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with given id !!"));
        
        if(userDto.getName()!=null && !userDto.getName().isBlank())
        	user.setName(userDto.getName());
        //email update
        
        if(userDto.getAbout()!=null && !userDto.getAbout().isBlank())
        	user.setAbout(userDto.getAbout());
        
        if(userDto.getGender()!=null && (userDto.getGender().equals("Male") || userDto.getGender().equals("Female")))
        	user.setGender(userDto.getGender());

        //save data
        User updatedUser = userRepository.save(user);
        UserResponseDto updatedDto = mapper.map(updatedUser, UserResponseDto.class);
        
        return ApiResponse.success(updatedDto,"User Updated SuccessFully");
    }

    @Override
    public ApiResponse<UserResponseDto> updateUserPassword(UserDtoRequest userDto, String email) {
        User user=userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User Not Found with given mail id !"));
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        User updatedUser = userRepository.save(user);
        UserResponseDto updatedDto = mapper.map(updatedUser, UserResponseDto.class);
        return ApiResponse.success(updatedDto,"User Updated SuccessFully");
    }

    @Override
    public ApiResponse<Void> deleteUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with given id !!"));


        user.getRoles().clear();
         userRepository.save(user);

        userRepository.delete(user);
        
        return ApiResponse.success("User Deleted SuccessFully WIth Id : "+userId);
    }

    @Override
    public ApiResponse<List<UserResponseDto>> getAllUser(int pageNumber, int pageSize, String sortBy, String sortDir) {

        Sort sort = (sortDir.equalsIgnoreCase("desc")) ? (Sort.by(sortBy).descending()) : (Sort.by(sortBy).ascending());

//        pageNumber default starts from 0
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        Page<User> page = userRepository.findAll(pageable);

        PaginationInfo paginationInfo = PaginationInfo.builder()
				.pageNumber(page.getNumber())
				.pageSize(page.getSize())
				.lastPage(page.isLast())
				.totalElements(page.getTotalElements())
				.hasNext(page.hasNext())
				.hasPreviuos(page.hasPrevious())
				.totalPages(page.getTotalPages())
				.build();
		
		List<UserResponseDto> content = page.getContent().stream()
				.map(u->mapper.map(u, UserResponseDto.class))
				.toList();
		
		return 	ApiResponse.successWithPagination(content,paginationInfo); 
      
    }

    @Override
    public ApiResponse<UserResponseDto> getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("user not found with given id !!"));
        return ApiResponse.success(mapper.map(user, UserResponseDto.class),"User data Fetched successfully");
    }

    @Override
    public  ApiResponse<UserResponseDto> getUserByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found with given email id !!"));
        return ApiResponse.success(mapper.map(user, UserResponseDto.class),"User data Fetched successfully");
    }

    @Override
    public ApiResponse<List<UserResponseDto>>  searchUser(String keyword) {
        List<User> users = userRepository.findByNameContaining(keyword);
        
        List<UserResponseDto> userDtos = users.stream()
        		.map(u->mapper.map(u, UserResponseDto.class))
        		.toList();
     
        return ApiResponse.success(userDtos," User fetched Successfully ");
    
    }

    @Override
    public Optional<User> findUserByEmailOptional(String email) {

        return userRepository.findByEmail(email);
    }


}
