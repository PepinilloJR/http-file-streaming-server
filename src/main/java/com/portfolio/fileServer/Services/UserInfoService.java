package com.portfolio.fileServer.Services;

import com.portfolio.fileServer.Components.UserInfoDetails;
import com.portfolio.fileServer.Entities.UserInfo;
import com.portfolio.fileServer.Repository.UserInfoRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UserInfoService implements UserDetailsService {

    private UserInfoRepository repository;
    private PasswordEncoder encoder;

    public UserInfoService(UserInfoRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws
            UsernameNotFoundException {
        UserInfo user = repository.findByName(username).orElseThrow(() ->
            new UsernameNotFoundException("User not found by provided name"));

        return new UserInfoDetails(user);
    }

    public String addUser(UserInfo userInfo) {

        userInfo.setPassword(encoder.encode(userInfo.getPassword()));
        repository.save(userInfo);
        return "User was registered";
    }
}
