package com.dak.tech.trigger.http;

import com.dak.tech.api.service.IAiService;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * @Title: OllamaController
 * @Author shabadak
 * @Package com.dak.tech.trigger.http
 * @Date 2025/12/25 9:59
 * @description
 */
@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/ollama")
public class OllamaController {

    @Resource
    private IAiService aiService;

    @GetMapping("generate_stream")
    public Flux<ChatResponse> generateStream(
            @RequestParam String model,
            @RequestParam String message) {
        System.out.println("model: " + model);
        return aiService.generateStream(model, message);
    }

    @GetMapping("generate_stream_rag")
    public Flux<ChatResponse> generateStreamRag(@RequestParam String model,
                                                @RequestParam String ragTag,
                                                @RequestParam String message) {
        return aiService.generateStreamRag(model, ragTag, message);
    }
}