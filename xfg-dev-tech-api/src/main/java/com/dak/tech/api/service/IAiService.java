package com.dak.tech.api.service;

import org.springframework.ai.chat.ChatResponse;
import reactor.core.publisher.Flux;

/**
 * @Title: IAiService
 * @Author shabadak
 * @Package com.dak.tech.api
 * @Date 2025/12/24 10:13
 * @description
 */
public interface IAiService {

    ChatResponse generate(String model, String message);

    Flux<ChatResponse> generateStream(String model, String message);

    Flux<ChatResponse> generateStreamRag(String model, String ragTag, String message);


}
