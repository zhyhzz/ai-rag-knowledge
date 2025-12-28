package com.dak.tech.api.model;

import lombok.Data;

import java.util.Map;

/**
 * @Title: QuestionItem
 * @Author shabadak
 * @Package com.dak.tech.api.model
 * @Date 2025/12/26 15:23
 * @description
 */
@Data
public class QuestionItem {

    private Integer questionNo;

    /** single_choice / multi_choice / judge */
    private String questionType;

    /** 题干 */
    private String stem;

    /** 选项 */
    private Map<String, String> options;

    /** 正确答案（单选：A，多选：A,C） */
    private String answer;

    /** 解析 */
    private String analysis;
}
