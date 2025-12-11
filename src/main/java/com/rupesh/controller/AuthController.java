package com.rupesh.controller;

import com.rupesh.modal.User;
import com.rupesh.response.SignUpRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {


    @PostMapping("/signup")
    public ResponseEntity<User> createUserHandler(@RequestBody SignUpRequest request){

        User user = new User();
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());

        return ResponseEntity.ok(user);
    }

}
