package com.paysmpoint.ppservice.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.paysmpoint.ppservice.domain.MemberToken;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MemberTokenMapper {

    int insert(MemberToken memberToken);

    int update(MemberToken memberToken);

    MemberToken selectById(@Param("memberTokenIdx") Long memberTokenIdx);

    MemberToken selectByRefreshToken(@Param("refreshToken") String refreshToken);

    List<MemberToken> selectActiveByMember(@Param("memberIdx") Long memberIdx,
                                         @Param("now") LocalDateTime now);


    MemberToken selectByAccessToken(@Param("accessToken") String accessToken);


    int updateById(@Param("memberTokenIdx") Long memberTokenIdx);


    int updateAllByMember(@Param("memberIdx") Long memberIdx);


    int deleteExpired(@Param("now") LocalDateTime now);


}
