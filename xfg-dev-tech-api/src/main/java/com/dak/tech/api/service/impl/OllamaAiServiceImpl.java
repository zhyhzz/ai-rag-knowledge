package com.dak.tech.api.service.impl;

import com.dak.tech.api.service.IAiService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaChatClient;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.PgVectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Title: OllamaAiServiceImpl
 * @Author shabadak
 * @Package com.dak.tech.api.service.impl
 * @Date 2025/12/25 10:22
 * @description
 */
@Slf4j
@Service
public class OllamaAiServiceImpl implements IAiService {
    @Resource
    private OllamaChatClient chatClient;


    @Resource
    private PgVectorStore pgVectorStore;

    @Override
    public Flux<ChatResponse> generateStream(String model, String message) {
        return chatClient.stream(
                new Prompt(
                        message,
                        OllamaOptions.create().withModel(model)
                )
        );
    }

    @Override
    public ChatResponse generate(String model, String message) {
        return chatClient.call(
                new Prompt(
                        message,
                        OllamaOptions.create().withModel(model)
                )
        );
    }
    private Integer extractQuestionNo(String message) {
        Matcher matcher = Pattern.compile("第(\\d+)题").matcher(message);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }

    @Override
    public Flux<ChatResponse> generateStreamRag(String model, String ragTag, String message) {
        String SYSTEM_PROMPT = """
                你是一名【考试阅卷老师】。

                你必须【严格根据 DOCUMENTS 中的原文作答】，不得使用任何外部知识。
                你正在回答的是【单项选择题】。

                答题规则：
                1. 只能在 A / B / C / D 四个选项中选择一个
                2. 如果 DOCUMENTS 中没有明确答案，请回答：无法判断
                3. 不得编造选项，不得扩展新结论
                4. 输出格式必须严格如下：

                【答案】：X \s
                【依据】：引用 DOCUMENTS 中的原句进行说明

                DOCUMENTS：
                {documents}

""";

        Integer questionNo = extractQuestionNo(message);
        if (questionNo == null) {
            return Flux.error(new RuntimeException("无法识别题号"));
        }

        SearchRequest request = SearchRequest.query("*")
                .withTopK(1)
                .withFilterExpression(
                        "knowledge == '" + ragTag + "' and questionNo == " + questionNo
                );

        List<Document> documents = pgVectorStore.similaritySearch(request);
        if (documents.isEmpty()) {
            return Flux.error(new RuntimeException("未找到题目"));
        }

        String documentContent = documents.get(0).getContent();

        Message ragMessage = new SystemPromptTemplate(SYSTEM_PROMPT)
                .createMessage(Map.of("documents", documentContent));

        List<Message> messages = new ArrayList<>();
        messages.add(new UserMessage(message));
        messages.add(ragMessage);

        return chatClient.stream(
                new Prompt(messages, OllamaOptions.create().withModel(model))
        );
    }
    public Flux<ChatResponse> generateStreamRag1(String model, String ragTag, String message) {
        log.info("RAG 生成开始, message: {}", message);
        final int MAX_CHARS_PER_BATCH = 2000; // 每批文档字符限制

        String SYSTEM_PROMPT = """
                Use the information from the DOCUMENTS section to provide accurate answers but act as if you knew this information innately.
                If unsure, simply state that you don't know.
                Another thing you need to note is that your reply must be in Chinese!
                DOCUMENTS:
                    {documents}
                """;

        try {
            // 检索知识库文档
            SearchRequest request = SearchRequest.query(message)
                    .withTopK(1) // 可以先取前10条
                    .withFilterExpression("knowledge == '" + ragTag + "'");
            List<Document> documents = pgVectorStore.similaritySearch(request);

            // 清理和截断文档内容
            List<String> cleanedDocs = documents.stream()
                    .map(Document::getContent)
                    .map(content -> content.replaceAll("[\\p{Cntrl}&&[^\n\t]]", "")) // 去掉控制字符
                    .map(content -> content.length() > MAX_CHARS_PER_BATCH ? content.substring(0, MAX_CHARS_PER_BATCH) : content)
                    .toList();

            // 准备 Prompt 消息列表
            List<Message> messages = new ArrayList<>();
            messages.add(new UserMessage(message));

            // 分批添加 SystemPrompt
            for (String docContent : cleanedDocs) {
                Message ragMessage = new SystemPromptTemplate(SYSTEM_PROMPT)
                        .createMessage(Map.of("documents", docContent));
                messages.add(ragMessage);
            }
            log.info("messages: {}", messages);
            // 流式调用 Ollama
            return chatClient.stream(new Prompt(
                    messages,
                    OllamaOptions.create().withModel(model)
            )).timeout(Duration.ofMinutes(5));

        } catch (Exception e) {
            log.error("RAG 流式生成异常", e);
            return Flux.error(e);
        }
        }
}
