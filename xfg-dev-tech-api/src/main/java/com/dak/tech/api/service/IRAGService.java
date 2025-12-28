package com.dak.tech.api.service;

import com.dak.tech.api.response.Response;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Title: IRAGService
 * @Author shabadak
 * @Package com.dak.tech.api.service
 * @Date 2025/12/26 0:51
 * @description
 */
public interface IRAGService {

    Response<List<String>> queryRagTagList();

    Response<String> uploadFile(String ragTag, List<MultipartFile> files);
}
