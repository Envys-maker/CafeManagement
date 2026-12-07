package com.cafe.util;

import com.cafe.model.Product;
import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Properties;
import java.util.UUID;

public final class ProductImageStore {

    private static final Path IMAGE_DIRECTORY = Paths.get(
            System.getProperty("user.home"), ".cafe-management", "product-images");
    private static final Path INDEX_FILE = IMAGE_DIRECTORY.resolve("images.properties");

    private ProductImageStore() {
    }

    public static void restoreImages(Iterable<Product> products) throws IOException {
        Properties index = readIndex();
        for (Product product : products) {
            String imagePath = index.getProperty(getProductKey(product));
            if (imagePath != null && Files.isRegularFile(Paths.get(imagePath))) {
                product.setImagePath(imagePath);
            }
        }
    }

    public static Image loadImage(File file, double width, double height) throws IOException {
        Image image = new Image(file.toURI().toString(), width, height, true, true, false);
        if (image.isError()) {
            throw new IOException("Không thể đọc hình ảnh đã chọn.", image.getException());
        }
        return image;
    }

    public static void saveImage(Product product, File source) throws IOException {
        String extension = getImageExtension(source.getName());
        Files.createDirectories(IMAGE_DIRECTORY);
        Path destination = IMAGE_DIRECTORY.resolve(UUID.randomUUID() + extension);
        Files.copy(source.toPath(), destination);

        product.setImagePath(destination.toString());
        rememberImage(product);
    }

    public static void rememberImage(Product product) throws IOException {
        if (product.getImagePath() == null || product.getImagePath().isBlank()) {
            return;
        }

        Files.createDirectories(IMAGE_DIRECTORY);
        Properties index = readIndex();
        index.setProperty(getProductKey(product), product.getImagePath());
        try (OutputStream output = Files.newOutputStream(INDEX_FILE)) {
            index.store(output, "Cafe Management product images");
        }
    }

    private static Properties readIndex() throws IOException {
        Properties index = new Properties();
        if (Files.exists(INDEX_FILE)) {
            try (InputStream input = Files.newInputStream(INDEX_FILE)) {
                index.load(input);
            }
        }
        return index;
    }

    private static String getProductKey(Product product) {
        String category = product.getCategory() == null ? "" : product.getCategory().trim();
        String name = product.getName() == null ? "" : product.getName().trim();
        return (category + "|" + name).toLowerCase(Locale.ROOT);
    }

    private static String getImageExtension(String filename) throws IOException {
        int dot = filename.lastIndexOf('.');
        if (dot < 0) {
            throw new IOException("Tệp hình ảnh không có phần mở rộng.");
        }

        String extension = filename.substring(dot).toLowerCase(Locale.ROOT);
        if (!extension.matches("\\.(png|jpe?g|gif|bmp)")) {
            throw new IOException("Định dạng ảnh không được hỗ trợ.");
        }
        return extension;
    }
}
