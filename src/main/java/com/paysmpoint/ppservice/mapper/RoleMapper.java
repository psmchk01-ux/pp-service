package com.paysmpoint.ppservice.mapper;


import com.paysmpoint.ppservice.domain.MemberRole;
import com.paysmpoint.ppservice.domain.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface RoleMapper {

    Integer selectIdByName(@Param("name") String name);

    // 단일 Role 조회
    Optional<Role> selectByMemberId(@Param("roleIdx") Integer roleIdx);

    // 모든 Role 조회
    List<Role> selectAll();

    // 회원 (member_idx) 기반 권한 조회
    List<Role> selectRolesByMemberIdx(@Param("memberIdx") Long memberIdx);

    // Role 추가
    int insert(Role role);

    // Role 수정
    int update(Role role);

    // Role 삭제
    int delete(@Param("roleIdx") Integer roleIdx);


}
