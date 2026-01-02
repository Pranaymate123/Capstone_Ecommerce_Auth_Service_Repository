package com.example.Spring_Security.dto.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleDtoRequest {
    private String roleId;
    private String roleName;
}
