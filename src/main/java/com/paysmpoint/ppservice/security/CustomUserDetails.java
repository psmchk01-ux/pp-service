package com.paysmpoint.ppservice.security;

import com.paysmpoint.ppservice.domain.Member;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
//@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final Member member;
    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(Member member,  List<? extends GrantedAuthority> authorities) {
        this.member = member;
        this.authorities = new ArrayList<>(authorities);;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return member.getPasswd();
    }

    @Override
    public String getUsername() {
        return member.getMemberId();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return member.getStatus().equals("A");
    }
}
