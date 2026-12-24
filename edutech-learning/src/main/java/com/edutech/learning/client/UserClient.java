package com.edutech.learning.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "EDUTECH-USER-SERVICE", configuration = UserClientConfiguration.class)
public interface UserClient {

    @GetMapping("/internal/users/by-email/{email}")
    UserInfoResponse getUserByEmail(
            @PathVariable("email") String email
    );

    record UserInfoResponse(
            Long id,
            String email,
            String role
    ) {}
}