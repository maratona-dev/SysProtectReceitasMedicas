package com.sysprotect.receitasmedicas.dto.response;

import java.util.List;
import java.util.UUID;

public class UserDTO {

    private UUID id;
    private String username;
    private String name;
    private List<String> roles;

    public UserDTO() {
    }

    public UserDTO(UUID id, String username, String name, List<String> roles) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.roles = roles;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
