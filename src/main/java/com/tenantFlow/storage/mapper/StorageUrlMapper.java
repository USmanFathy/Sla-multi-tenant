package com.tenantFlow.storage.mapper;

import com.tenantFlow.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StorageUrlMapper {

    private final StorageService storageService;

    @Named("toStorageUrl")
    public String toStorageUrl(String key) {

        if (key == null || key.isBlank()) {
            return null;
        }

        return storageService.getUrl(key);
    }
}