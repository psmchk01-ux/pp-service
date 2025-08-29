package com.paysmpoint.ppservice.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PartnerMapper {

    /** pcode로 partner_idx 단일 조회 (없으면 null) */
    Integer selectIdxByPcode(@Param("pcode") String pcode);
}