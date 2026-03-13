package com.revconnect.creatorservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "post-service", url = "http://localhost:8082") // Or through Eureka if registered
public interface PostClient {

    @GetMapping("/posts/user/{userId}")
    List<Object> getPostsByUserId(@PathVariable("userId") Long userId);
}
