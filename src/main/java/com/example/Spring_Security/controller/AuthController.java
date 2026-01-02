package com.example.Spring_Security.controller;

import java.security.Principal;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Spring_Security.dto.request.JwtRequest;
import com.example.Spring_Security.dto.request.UserDtoRequest;
import com.example.Spring_Security.dto.response.ApiResponse;
import com.example.Spring_Security.dto.response.JwtResponse;
import com.example.Spring_Security.dto.response.UserResponseDto;
import com.example.Spring_Security.exception.BadApiRequestException;
import com.example.Spring_Security.security.JwtHelper;
import com.example.Spring_Security.services.UserService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private UserDetailsService userDetailsService;
	
	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private AuthenticationManager manager;

	@Autowired
	private UserService userService;

	@Autowired
	private JwtHelper helper;
	private Logger logger = LoggerFactory.getLogger(AuthController.class);

	@PostMapping("/login")
	public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) {
		this.doAuthenticate(request.getEmail(), request.getPassword());
		UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
		String token = this.helper.generateToken(userDetails);
		UserResponseDto userDto = modelMapper.map(userDetails, UserResponseDto.class);
		JwtResponse response = JwtResponse.builder().jwtToken(token).user(userDto).build();
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	private void doAuthenticate(String email, String password) {

		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(email, password);
		try {
			manager.authenticate(authentication);
		} catch (BadCredentialsException e) {
			throw new BadApiRequestException(" Invalid Username or Password  !!");
		}

	}
	
	 //create
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(@Valid @RequestBody UserDtoRequest userDto) {
        
        
        return ResponseEntity.status(201).body(userService.createUser(userDto));
    }

	@GetMapping("/current")
	public ResponseEntity<UserDtoRequest> getCurrentUser(Principal principal) {
		String name = principal.getName();
		return new ResponseEntity<>(modelMapper.map(userDetailsService.loadUserByUsername(name), UserDtoRequest.class),
				HttpStatus.OK);

	}
		
	
}
