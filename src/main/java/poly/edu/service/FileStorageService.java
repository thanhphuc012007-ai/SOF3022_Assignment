package poly.edu.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp", "svg");
    private static final Set<String> ATTACHMENT_EXTENSIONS = Set.of("pdf", "doc", "docx", "png", "jpg", "jpeg");

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(root.resolve("packages"));
        Files.createDirectories(root.resolve("attachments"));
    }

    /**
     * Lưu ảnh gói tư vấn và trả về đường dẫn tương đối dùng trong template (uploads/packages/...).
     */
    public String storePackageImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("validation.package.image.type");
        }
        String filename = UUID.randomUUID() + "." + extension;
        copy(file, root.resolve("packages").resolve(filename));
        return "uploads/packages/" + filename;
    }

    /**
     * Lưu tài liệu đính kèm. Trả về tên file gốc để hiển thị cho người dùng.
     */
    public String storeAttachment(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!ATTACHMENT_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("validation.attachment.type");
        }
        String filename = UUID.randomUUID() + "." + extension;
        copy(file, root.resolve("attachments").resolve(filename));
        return StringUtils.cleanPath(file.getOriginalFilename());
    }

    public Path getRoot() {
        return root;
    }

    private void copy(MultipartFile file, Path destination) {
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Không lưu được file upload", ex);
        }
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null) {
            return "";
        }
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) {
            return "";
        }
        return originalFilename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
