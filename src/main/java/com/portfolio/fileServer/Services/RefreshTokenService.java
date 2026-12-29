package com.portfolio.fileServer.Services;

import com.portfolio.fileServer.Entities.RefreshToken;
import com.portfolio.fileServer.Repository.RefreshTokenRepository;
import com.portfolio.fileServer.Repository.UserInfoRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.PublicKey;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    @Value("${security.expirationRefresh}")
    private Integer refreshTokenDuration;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserInfoRepository userInfoRepository;

    public RefreshToken createRefreshToken(String username) {
        var token = new RefreshToken();
        token.setUserInfo(userInfoRepository.findByName(username).get());
        token.setExpDate(Instant.now().plusSeconds(refreshTokenDuration));
        token.setToken(UUID.randomUUID().toString());
        return refreshTokenRepository.save(token);
    }

    public boolean deleteExistingRefreshToken(String username) {
        if (!refreshTokenRepository.findByUserInfo_Name(username).isPresent()) {
            return false;
        }
        RefreshToken token = refreshTokenRepository.findByUserInfo_Name(username).get();
        refreshTokenRepository.delete(token);
        return true;
    }

    public boolean isTokenExpired(RefreshToken token) {
        return token.getExpDate().isBefore(Instant.now());
    }

}
