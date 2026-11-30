package com.tenantFlow.validation;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;

import java.io.IOException;
import java.util.Locale;

@Component
public class AvatarValidator {

    private static final long MAX_SIZE = 2 * 1024 * 1024;

    private static final int MAX_DIMENSION = 4096;

    public void validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        if (file.getSize() > MAX_SIZE) {
            throw invalid("Avatar must not exceed 2 MB");
        }

        try (
                var input = file.getInputStream();
                ImageInputStream imageInput =
                        ImageIO.createImageInputStream(input)
        ) {

            if (imageInput == null) {
                throw invalid("Invalid image");
            }

            var readers = ImageIO.getImageReaders(imageInput);

            if (!readers.hasNext()) {
                throw invalid("Invalid image");
            }

            var reader = readers.next();

            try {

                reader.setInput(imageInput);

                String format = reader.getFormatName()
                        .toLowerCase(Locale.ROOT);

                if (!format.equals("jpeg")
                        && !format.equals("png")) {

                    throw invalid("Only JPEG and PNG are allowed");
                }

                if (reader.getWidth(0) > MAX_DIMENSION
                        || reader.getHeight(0) > MAX_DIMENSION) {

                    throw invalid("Image dimensions are too large");
                }

                String filename = file.getOriginalFilename();

                filename = filename == null
                        ? ""
                        : filename.toLowerCase(Locale.ROOT);

                boolean validExtension =
                        format.equals("png")
                                ? filename.endsWith(".png")
                                : filename.endsWith(".jpg")
                                || filename.endsWith(".jpeg");

                if (!validExtension) {
                    throw invalid("Invalid image extension");
                }

                reader.read(0);

            } finally {

                reader.dispose();
            }

        } catch (IOException e) {

            throw invalid("Invalid image");
        }
    }

    private ResponseStatusException invalid(String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}