package com.portfolio.fileServer.Controllers;

import com.portfolio.fileServer.Entities.AuthRequest;
import com.portfolio.fileServer.Entities.RefreshToken;
import com.portfolio.fileServer.Entities.UserInfo;
import com.portfolio.fileServer.Repository.RefreshTokenRepository;
import com.portfolio.fileServer.Services.JwtService;
import com.portfolio.fileServer.Services.RefreshTokenService;
import com.portfolio.fileServer.Services.UserInfoService;
import com.portfolio.fileServer.dto.RequestNewUser;
import com.portfolio.fileServer.dto.RequestRefTokenAuthDto;
import com.portfolio.fileServer.dto.RequestTokenAuthDto;
import com.portfolio.fileServer.dto.ResponseRefTokenAuthDto;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${security.expiration}")
    private Long tokenDuration;
    private  UserInfoService service;
    private  JwtService jwtService;
    private RefreshTokenService refreshTokenService;
    private  AuthenticationManager authenticationManager;
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    public UserController(UserInfoService service, JwtService jwtService, AuthenticationManager authenticationManager,
                          RefreshTokenService refreshTokenService, RefreshTokenRepository refreshTokenRepository) {
        this.service = service;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenRepository =refreshTokenRepository;
    }

    @PostMapping("/addNewUser")
    public ResponseEntity<String> addNewUser(@RequestBody RequestNewUser userInfo) {
        String result = service.addUser(new UserInfo(userInfo.username(), userInfo.password()));
        return ResponseEntity.status(200).body(result);
    }


    @PostMapping("/generateToken")
    public ResponseEntity<?> aunthenticateAndGetToken(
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

            // try finding the refresh token
            // after a login the last refresh token is invalid
            refreshTokenService.deleteExistingRefreshToken(authRequest.getUsername());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(authRequest.getUsername());


            ResponseCookie cookieAuth = ResponseCookie.from("authToken", token)
                    .httpOnly(true)
                    .secure(false) // Cambiar a true en producción con HTTPS
                    .path("/")
                    .maxAge(Duration.ofMinutes(tokenDuration))
                    .sameSite("Lax")
                    .build();

            ResponseCookie cookieRefresh = ResponseCookie.from("refreshToken", refreshToken.getToken())
                    .httpOnly(true)
                    .secure(false) // Cambiar a true en producción con HTTPS
                    .path("/")
                    .sameSite("Lax")
                    .build();

            response.addHeader(HttpHeaders.SET_COOKIE, cookieAuth.toString());

            return ResponseEntity.status(200).body(new RequestTokenAuthDto(token, refreshToken.getToken()));
        } else {
            //throw new UsernameNotFoundException("Invalid user request!");
            return (ResponseEntity.status(404).body("Invalid refresh token."));

        }
    }

    @PostMapping("/refreshToken")
    public ResponseEntity<?> refreshToken(
            @RequestBody RequestRefTokenAuthDto request,
            HttpServletResponse response
    ) {

        return refreshTokenRepository.findByToken(request.token()).map(token ->  {
            if (refreshTokenService.isTokenExpired(token)) {
                refreshTokenService.deleteExistingRefreshToken(token.getUserInfo().getName());
                return ResponseEntity.badRequest().body("Refresh token expired, log in again.");
            }

            String newJwt = jwtService.generateToken(token.getUserInfo().getName());

            ResponseCookie cookieAuth = ResponseCookie.from("authToken", newJwt)
                    .httpOnly(true)
                    .secure(false) // Cambiar a true en producción con HTTPS
                    .path("/")
                    .maxAge(Duration.ofMinutes(tokenDuration))
                    .sameSite("Lax")
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookieAuth.toString());


            ResponseRefTokenAuthDto responseDto = new ResponseRefTokenAuthDto(newJwt);
            return ResponseEntity.ok().body(responseDto);
        })
                .orElse(ResponseEntity.status(401).body("Invalid refresh token."));


    }

}
