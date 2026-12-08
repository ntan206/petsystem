package util;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;

public final class ProductImageStore {

    private static final List<String> EXTENSIONS = List.of("jpg", "png");

    private ProductImageStore() {
    }

    public static Path find(String productId) {
        Path directory = imageDirectory();
        for (String extension : EXTENSIONS) {
            Path image = directory.resolve(safeProductId(productId) + "." + extension);
            if (Files.isRegularFile(image)) {
                return image;
            }
        }
        return null;
    }

    public static URL findBundled(String productName) {
        if (productName == null || productName.isBlank()) {
            return null;
        }

        String normalized = Normalizer.normalize(productName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        String imageName = null;

        if (normalized.contains("snack")) {
            imageName = "Snack.png";
        } else if (normalized.contains("pate")) {
            imageName = "pate_meo.png";
        } else if (normalized.contains("royal")) {
            imageName = "hat_Royal.png";
        } else if (normalized.contains("vong co")) {
            imageName = "vong_co.png";
        } else if (normalized.contains("bong cao su")) {
            imageName = "bong_caosu.png";
        } else if (normalized.contains("sua tam")) {
            imageName = "Sua_tam.png";
        } else if (normalized.contains("cat ve sinh meo")) {
            imageName = "cat_VS_meo.png";
        } else if (normalized.contains("cat ve sinh cho")) {
            imageName = "cat_VS_cho.png";
        } else if (normalized.contains("cam con lon") || normalized.contains("cam lon")) {
            imageName = "cam_Lon.png";
        } else if (normalized.contains("do ve sinh")) {
            imageName = "do_VeSinh.png";
        } else if (normalized.contains("hat thuc an meo")) {
            imageName = "hat_thucan_meo.png";
        } else if (normalized.contains("bat dung do an")) {
            imageName = "bat_dung_do_an.png";
        }

        return imageName == null ? null : ProductImageStore.class.getResource("/img/" + imageName);
    }

    public static BufferedImage readImage(Path imagePath) throws IOException {
        String extension = extensionOf(imagePath);
        if (!EXTENSIONS.contains(extension)) {
            throw new IOException("Chỉ chấp nhận ảnh định dạng JPG hoặc PNG.");
        }

        try (ImageInputStream input = ImageIO.createImageInputStream(imagePath.toFile())) {
            if (input == null) {
                throw new IOException("Không thể đọc tệp ảnh đã chọn.");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IOException("Tệp đã chọn không phải ảnh JPG hoặc PNG hợp lệ.");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                String expectedFormat = "jpg".equals(extension) ? "jpeg" : "png";
                if (!expectedFormat.equals(format)) {
                    throw new IOException("Phần mở rộng tệp không khớp với định dạng ảnh.");
                }

                BufferedImage image = reader.read(0);
                if (image == null) {
                    throw new IOException("Không thể giải mã tệp ảnh đã chọn.");
                }
                return image;
            } finally {
                reader.dispose();
            }
        }
    }

    public static Path save(String productId, Path source) throws IOException {
        readImage(source);
        String extension = extensionOf(source);
        Path directory = imageDirectory();
        Files.createDirectories(directory);

        String id = safeProductId(productId);
        Path target = directory.resolve(id + "." + extension);
        Path temporary = Files.createTempFile(directory, id + "-", "." + extension);
        try {
            Files.copy(source, temporary, StandardCopyOption.REPLACE_EXISTING);
            readImage(temporary);
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }

            String otherExtension = "jpg".equals(extension) ? "png" : "jpg";
            Files.deleteIfExists(directory.resolve(id + "." + otherExtension));
            return target;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static void delete(String productId) throws IOException {
        String id = safeProductId(productId);
        Path directory = imageDirectory();
        for (String extension : EXTENSIONS) {
            Files.deleteIfExists(directory.resolve(id + "." + extension));
        }
    }

    private static Path imageDirectory() {
        return Path.of(System.getProperty("user.home"), ".piox", "product-images");
    }

    private static String safeProductId(String productId) {
        if (productId == null || !productId.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
        }
        return productId;
    }

    private static String extensionOf(Path path) throws IOException {
        if (path == null || !Files.isRegularFile(path)) {
            throw new IOException("Không tìm thấy tệp ảnh đã chọn.");
        }
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            throw new IOException("Ảnh phải có phần mở rộng .jpg hoặc .png.");
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
