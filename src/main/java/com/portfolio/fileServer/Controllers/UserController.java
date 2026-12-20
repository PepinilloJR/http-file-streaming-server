package com.portfolio.fileServer.Controllers;

import com.portfolio.fileServer.Entities.AuthRequest;
import com.portfolio.fileServer.Entities.UserInfo;
import com.portfolio.fileServer.Services.JwtService;
import com.portfolio.fileServer.Services.UserInfoService;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "${fileServer.cors}")

@AllArgsConstructor
@NoArgsConstructor
public class UserController {

    private  UserInfoService service;
    private  JwtService jwtService;
    private  AuthenticationManager authenticationManager;

    // for now the users are added manually on the database

    @PostMapping("/addNewUser")
    public String addNewUser(@RequestBody UserInfo userInfo) {
        return service.addUser(userInfo);
    }

    @PostMapping("/generateToken")
    public String aunthenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                authRequest.getUsername(), authRequest.getPassword()
        ));

        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(authRequest.getUsername());
        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }

    }

}
