package com.tenantFlow.storage;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
public interface StorageService {

    String upload(MultipartFile file, String directory);

    void delete(String key);

    String getUrl(String key);
    String copy(String sourceKey, String targetDirectory);
    Resource read(String key);
}