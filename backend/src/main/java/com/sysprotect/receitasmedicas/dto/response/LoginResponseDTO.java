package com.sysprotect.receitasmedicas.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class LoginResponseDTO {

    private String accessToken;
    private String tokenType = "Bearer";
    private long expiresIn;
    private UserDTO user;

    @JsonIgnore
    private String refreshToken;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String accessToken, long expiresIn, UserDTO user) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public LoginResponseDTO(String accessToken, long expiresIn, UserDTO user, String refreshToken) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.user = user;
        this.refreshToken = refreshToken;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @JsonIgnore
    public String getRefreshToken() {
        return refreshToken;
    }

    @JsonIgnore
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
