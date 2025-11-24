package com.example.rental_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.example.rental_service.dto.UserInfo;

@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/user/{id}")
    String getUsernameById(@PathVariable("id") Long id);

    @GetMapping("/user/{id}/info")
    UserInfo getUserInfo(@PathVariable("id") Long id);
}