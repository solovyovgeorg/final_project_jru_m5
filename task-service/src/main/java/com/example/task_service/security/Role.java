package com.example.task_service.security;
import org.springframework.security.core.GrantedAuthority;
public class Role implements GrantedAuthority {

    private Long id;
    private String authority;

    public Role() {
    }

    public Role(String authority) {
        this.authority = authority;
    }
    public String getAuthority() {
        return authority;
    }


}