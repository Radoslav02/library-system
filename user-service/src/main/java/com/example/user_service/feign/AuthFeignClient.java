package com.example.user_service.feign;

import com.example.user_service.dto.UserLoginRequest;
import com.example.user_service.dto.UserRegisterRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-service")
public interface AuthFeignClient {

    @PostMapping("/users/validate")
    boolean validateUser(@RequestBody UserLoginRequest request);

    @PostMapping("/users/register")
    ResponseEntity<?> registerUser(@RequestBody UserRegisterRequest request);
}
