package com.dak.tech.api.parser;

import com.dak.tech.api.model.QuestionItem;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Title: QuestionParser
 * @Author shabadak
 * @Package com.dak.tech.api.parser
 * @Date 2025/12/26 15:25
 * @description
 */
@Slf4j
public class QuestionParser {

    private static final Pattern QUESTION_PATTERN =
            Pattern.compile("第(\\d+)题[:：](.*)");

    private static final Pattern OPTION_PATTERN =
            Pattern.compile("([A-D])\\.\\s*(.*)");

    private static final Pattern ANSWER_PATTERN =
            Pattern.compile("答案[:：]\\s*([A-D,]+)");

    private static final Pattern ANALYSIS_PATTERN =
            Pattern.compile("解析[:：]\\s*(.*)");

    public static List<QuestionItem> parse(String content) {

        List<QuestionItem> result = new ArrayList<>();

        String[] lines = content.split("\\n");

        QuestionItem current = null;

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            // 1. 识别题目
            Matcher qMatcher = QUESTION_PATTERN.matcher(line);
            if (qMatcher.find()) {
                current = new QuestionItem();
                current.setQuestionNo(Integer.parseInt(qMatcher.group(1)));
                current.setStem(qMatcher.group(2));
                current.setQuestionType("single_choice");
                current.setOptions(new LinkedHashMap<>());
                result.add(current);
                continue;
            }

            // 2. 识别选项
            if (current != null) {
                Matcher oMatcher = OPTION_PATTERN.matcher(line);
                if (oMatcher.find()) {
                    current.getOptions()
                            .put(oMatcher.group(1), oMatcher.group(2));
                }
            }

            // 3. 答案
            Matcher aMatcher = ANSWER_PATTERN.matcher(line);
            if (aMatcher.find()) {
                current.setAnswer(aMatcher.group(1));
                continue;
            }

            // 4. 解析
            Matcher anMatcher = ANALYSIS_PATTERN.matcher(line);
            if (anMatcher.find()) {
                current.setAnalysis(anMatcher.group(1));
            }
        }

        return result;
    }
}
