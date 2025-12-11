package com.rupesh.response;

import com.rupesh.domain.User_Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private Long id;
    private String email;
    private String fullName;
    private String otp;
    private String jwt;
    private User_Role role;
}
