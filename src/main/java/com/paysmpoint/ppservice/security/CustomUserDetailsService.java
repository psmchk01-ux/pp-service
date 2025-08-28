package com.paysmpoint.ppservice.security;

import com.paysmpoint.ppservice.domain.Member;
import com.paysmpoint.ppservice.domain.Role;
import com.paysmpoint.ppservice.mapper.MemberMapper;
import com.paysmpoint.ppservice.mapper.MemberRoleMapper;
import com.paysmpoint.ppservice.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberMapper memberMapper;
    private final RoleMapper roleMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Member member = memberMapper.selectByMemberId(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<Role> roles = roleMapper.selectRolesByMemberIdx(member.getMemberIdx());

        List<SimpleGrantedAuthority> authorities = roles.stream().map(role -> new SimpleGrantedAuthority(role.getRoleUser()))
                .collect(Collectors.toList());

        return new CustomUserDetails(member, authorities);
    }
}
