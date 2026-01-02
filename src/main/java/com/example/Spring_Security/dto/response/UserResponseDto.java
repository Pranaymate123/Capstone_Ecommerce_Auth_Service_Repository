package com.example.Spring_Security.dto.response;

import java.util.HashSet;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponseDto {

	private Long id;

	private String userId;

	private String name;

	private String email;


	private String gender;

	private String about;

	private Set<RoleResponseDto> roles = new HashSet<>();
}
