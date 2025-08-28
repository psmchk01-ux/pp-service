package com.paysmpoint.ppservice.global.validation;

public class ValidationGroups {

    // 등록시 필수 항목을 검사하는 그룹
    public interface NotEmptyGroup {};

    // 수정시 필수 항목을 검사하는 그룹
    public interface NotEmptyModifyGroup  {};

    public interface PatternCheckGroup {};
}