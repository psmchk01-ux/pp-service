package com.paysmpoint.ppservice.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface TermsAgreementMapper {
    int insert(@Param("memberIdx") Long memberIdx,
               @Param("terms1") boolean terms1,
               @Param("terms2") boolean terms2,
               @Param("terms3") boolean terms3);
}