package com.dak.tech.trigger.http;

import com.dak.tech.api.response.Response;
import com.dak.tech.api.service.IRAGService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Title: RAGController
 * @Author shabadak
 * @Package com.dak.tech.trigger.http
 * @Date 2025/12/26 0:50
 * @description
 */
@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/rag/")
public class RAGController {

    @Resource
    private IRAGService ragService;

    @GetMapping("query_rag_tag_list")
    public Response<List<String>> queryRagTagList() {
        return ragService.queryRagTagList();
    }

    @PostMapping(value = "file/upload", headers = "content-type=multipart/form-data")
    public Response<String> uploadFile(@RequestParam String ragTag,
                                       @RequestParam("file") List<MultipartFile> files) {
        return ragService.uploadFile(ragTag, files);
    }
}
