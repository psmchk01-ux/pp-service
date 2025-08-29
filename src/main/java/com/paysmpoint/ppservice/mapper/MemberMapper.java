package com.paysmpoint.ppservice.mapper;


import com.paysmpoint.ppservice.domain.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface MemberMapper {


    /**
     * 회원 상세 조회 (by memberId)
     */
    Optional<Member> selectByMemberId(@Param("memberId") String memberId);


    /**
     * 회원 상세 조회 (by memberIdx)
     */
    Optional<Member> selectByMemberIdx(@Param("memberIdx") Long memberIdx);

    /**
     * 회원 아이디 조회 (by memberIdx)
     */
    String selectIdByIdx(@Param("memberIdx") Long memberIdx);

    /**
     * 회원 키 조회 (by memberId)
     */
    Long selectIdxById(@Param("memberId") String memberId);


    /**
     * 아이디 찾기 (CI)
     */
    Long selectIdByCi(@Param("ci") String ci);

    /**
     * 아이디 찾기 (ci, memberId)
     */
    Long selectIdByCiAndMemberId(@Param("ci") String ci, @Param("memberId") String memberId);



    List<Member> selectAll();

    int insert(Member member);

    int update(Member member);







}
