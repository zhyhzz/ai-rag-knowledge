package com.dak.tech.api.service.impl;

import com.dak.tech.api.response.Response;
import com.dak.tech.api.service.IRAGService;
import jakarta.annotation.Resource;
import org.redisson.api.RList;
import org.redisson.api.RedissonClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.PgVectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * @Title: IRAGServiceImpl
 * @Author shabadak
 * @Package com.dak.tech.api.service.impl
 * @Date 2025/12/26 0:53
 * @description
 */

@Service
public class IRAGServiceImpl implements IRAGService {

    @Resource
    private TokenTextSplitter tokenTextSplitter;

    @Resource
    private PgVectorStore pgVectorStore;

    @Resource
    private RedissonClient redissonClient;

    @Override
    public Response<List<String>> queryRagTagList() {
        RList<String> elements = redissonClient.getList("ragTag");
        return Response.<List<String>>builder()
                .code("0000")
                .info("调用成功")
                .data(new ArrayList<>(elements))
                .build();
    }

    @Override
    public Response<String> uploadFile(String ragTag, List<MultipartFile> files) {
        System.out.println("上传知识库开始 {"+ ragTag);
        for (MultipartFile file : files) {
            try {
                TikaDocumentReader documentReader = new TikaDocumentReader(file.getResource());
                List<Document> documents = documentReader.get();
                List<Document> documentSplitterList = tokenTextSplitter.apply(documents);

                // 添加知识库标签
                documents.forEach(doc -> doc.getMetadata().put("knowledge", ragTag));
                documentSplitterList.forEach(doc -> doc.getMetadata().put("knowledge", ragTag));

                pgVectorStore.accept(documentSplitterList);

                // 添加知识库记录
                RList<String> elements = redissonClient.getList("ragTag");
                if (!elements.contains(ragTag)) {
                    elements.add(ragTag);
                }

            } catch (Exception e) {
//                log.error("文件上传失败: {}", file.getOriginalFilename(), e);
                return Response.<String>builder()
                        .code("9999")
                        .info("文件上传失败: " + file.getOriginalFilename())
                        .build();
            }
        }

        System.out.println("上传知识库完成 {}"+ ragTag);
        return Response.<String>builder().code("0000").info("调用成功").build();
    }
}