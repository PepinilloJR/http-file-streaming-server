package com.portfolio.fileServer.Controllers;

import com.portfolio.fileServer.Entities.AuthRequest;
import com.portfolio.fileServer.Entities.UserInfo;
import com.portfolio.fileServer.Services.JwtService;
import com.portfolio.fileServer.Services.UserInfoService;
import com.portfolio.fileServer.dto.RequestNewUser;
import com.portfolio.fileServer.dto.RequestTokenAuthDto;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")

public class UserController {

    private  UserInfoService service;
    private  JwtService jwtService;
    private  AuthenticationManager authenticationManager;

    @Autowired
    public UserController(UserInfoService service, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.service = service;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;

    }

    @PostMapping("/addNewUser")
    public ResponseEntity<String> addNewUser(@RequestBody RequestNewUser userInfo) {
        String result = service.addUser(new UserInfo(userInfo.username(), userInfo.password()));
        return ResponseEntity.status(200).body(result);
    }

    /*
    @PostMapping("/generateToken")
    public RequestTokenAuthDto aunthenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                authRequest.getUsername(), authRequest.getPassword()
        ));

        if (authentication.isAuthenticated()) {
            return new RequestTokenAuthDto(jwtService.generateToken(authRequest.getUsername()));
        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }

    }*/

    @PostMapping("/generateToken")
    public RequestTokenAuthDto aunthenticateAndGetToken(
            @RequestBody AuthRequest authRequest,
            HttpServletResponse response
    ) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authRequest.getUsername(),
                        authRequest.getPassword()
                )
        );

        if (authentication.isAuthenticated()) {

            String token = jwtService.generateToken(authRequest.getUsername());

            ResponseCookie cookie = ResponseCookie.from("authToken", token)
                    .httpOnly(true)
                    .secure(false) // Cambiar a true en producción con HTTPS
                    .path("/")
                    .maxAge(Duration.ofMinutes(30))
                    .sameSite("Lax")
                    .build();

            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

            return new RequestTokenAuthDto(token);

        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }
    }

}
