package com.pulse.controller.test;

import com.pulse.api.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ping")
public class Ping {

    @GetMapping("")
    public ResponseEntity<ApiResponse<String>> ping() {
        return new ResponseEntity<>(
                new ApiResponse<>(
                        "Success",
                        "Hello World!"
                ),
                HttpStatus.OK
        );
    }
}
