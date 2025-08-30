package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.domain.MemberRole;
import com.paysmpoint.ppservice.mapper.MemberRoleMapper;
import com.paysmpoint.ppservice.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Log4j2
@Service
@RequiredArgsConstructor
public class MemberRoleServiceImpl implements MemberRoleService {

    private final RoleMapper roleMapper;
    private final MemberRoleMapper memberRoleMapper;

    @Override
    @Transactional
    public void assignDefaultRole(Long memberIdx) {
        Integer roleIdx = roleMapper.selectIdByName("ROLE_USER");
        if (roleIdx == null) {
            // 운영에서는 마이그레이션/시드 스크립트로 ROLE_USER를 반드시 만들어두세요.
            throw new IllegalStateException("ROLE_USER not found. Seed role table first.");
        }

        MemberRole memberRole = new MemberRole();
        memberRole.setMemberIdx(memberIdx);
        memberRole.setRoleIdx(roleIdx);

        int n = memberRoleMapper.insert(memberRole);
        log.debug("^^ Assigned ROLE_USER to memberIdx={}, inserted={}", memberIdx, n);
    }
}
