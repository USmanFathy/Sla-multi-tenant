package com.tenantFlow.storage;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

public final class AvatarResponseFactory {

    private AvatarResponseFactory() {}

    public static ResponseEntity<Resource> create(
            Resource resource
    ) {

        String filename = resource.getFilename();

        if (filename == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND
            );
        }

        filename = filename.toLowerCase(Locale.ROOT);

        MediaType mediaType;

        if (filename.endsWith(".png")) {

            mediaType = MediaType.IMAGE_PNG;

        } else if (filename.endsWith(".jpg")
                || filename.endsWith(".jpeg")) {

            mediaType = MediaType.IMAGE_JPEG;

        } else {

            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE
            );
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline"
                )
                .body(resource);
    }
}