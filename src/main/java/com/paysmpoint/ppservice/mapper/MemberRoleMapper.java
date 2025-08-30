package com.paysmpoint.ppservice.mapper;


import com.paysmpoint.ppservice.domain.MemberRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberRoleMapper {
    // 회원(memberIdx) 기반 권한 매핑 조회
    List<MemberRole> selectByMemberIdx(@Param("memberIdx") Long memberIdx);

    List<String> selectRoleNamesByMember(@Param("memberIdx") Long memberIdx);

    // 회원에 Role 추가
    int insert(MemberRole memberRole);

    // 회원의 Role 삭제 (특정 roleIdx)
    int delete(@Param("memberIdx") Long memberIdx, @Param("roleIdx") Integer roleIdx);

    // 회원의 모든 Role 삭제
    int deleteAllByMemberIdx(@Param("memberIdx") Long memberIdx);
}
