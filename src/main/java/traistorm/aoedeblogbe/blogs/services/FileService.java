package traistorm.aoedeblogbe.blogs.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import traistorm.aoedeblogbe.blogs.repositories.PostRepository;
import traistorm.aoedeblogbe.constants.FileType;
import traistorm.aoedeblogbe.constants.FileUploadPath;
import traistorm.aoedeblogbe.constants.ImageType;
import traistorm.aoedeblogbe.core.BadRequestAlertException;
import traistorm.aoedeblogbe.dtos.AIModDTO;
import traistorm.aoedeblogbe.dtos.ImageUploadedDTO;
import traistorm.aoedeblogbe.dtos.MusicDTO;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.masterdata.repositories.UserRepository;
import traistorm.aoedeblogbe.security.SecurityUtils;
import traistorm.aoedeblogbe.utils.DateUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class FileService {
    private UserRepository userRepository;

    private PostRepository postRepository;

    @Autowired
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Autowired
    public void setPostRepository(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Autowired
    private CacheManager cacheManager;

    @Value("${base-url}")
    private String baseUrl;

    public String uploadFile(MultipartFile file, String type) {
        try {
            String uploadFolder = FileUploadPath.BLOGS_IMAGES_FOLDER;
            String UPLOAD_DIR = System.getProperty("user.dir") + FileUploadPath.BLOGS_IMAGES_PATH;
            if (Objects.equals(type, FileType.THUMBNAIL_IMAGE)) {
                UPLOAD_DIR = System.getProperty("user.dir") + FileUploadPath.THUMBNAIL_IMAGE_UPLOAD_PATH;
                uploadFolder = FileUploadPath.THUMBNAIL_IMAGE_UPLOAD_FOLDER;
            }

            // Build new file name
            String username;
            if (Objects.nonNull(SecurityUtils.getUserId())) {
                User user = userRepository.findById(SecurityUtils.getUserId()).get();
                username = user.getUsername();
            } else {
                username = "anonymous";
            }
            String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
            StringBuilder newFileName = new StringBuilder();
            String fileNameRemoveSpace = file.getOriginalFilename().replaceAll(" ", "").replaceAll("\\.[^.]+$", "");;
            newFileName.append(System.currentTimeMillis()).append("-").append(fileNameRemoveSpace).append("-").append(username).append("-").append(DateUtils.convertDateToString(System.currentTimeMillis(), "dd_MM_yyyy")).append(".").append(extension);
            File imageFile = new File(UPLOAD_DIR, newFileName.toString());
            file.transferTo(imageFile); // Lưu file vào thư mụcz
            // Get file url
            return baseUrl + "/api/file/images" + uploadFolder + newFileName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Cacheable(cacheNames = "images")
    public ResponseEntity<?> getImageDefault(String filename) {
        return null;
    }

    @Cacheable(cacheNames = "images", key = "#filePath")
    public ResponseEntity<?> getImage(String filePath) {
        // String realFilePath = filePath.replace("~", "/");
        String UPLOAD_DIR = System.getProperty("user.dir") + FileUploadPath.FILE_UPLOAD_FOLDER + filePath;
        File imageFile = new File(UPLOAD_DIR);

        if (!imageFile.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        try {
            // Đọc file vào byte array
            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());

            // Tạo InputStreamResource từ byte array
            ByteArrayResource resource = new ByteArrayResource(imageBytes);

            // Xác định loại nội dung dựa trên phần mở rộng của file
            String contentType = determineContentType(filePath);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + imageFile.getName() + "\"")
                    .contentType(MediaType.parseMediaType(contentType)) // Thiết lập loại nội dung hình ảnh
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private String determineContentType(String filename) {
        if (filename.endsWith(".png")) {
            return ImageType.PNG_IMAGE;
        } else if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return ImageType.JPEG_IMAGE;
        } else if (filename.endsWith(".gif")) {
            return ImageType.GIF_IMAGE;
        } else {
            return "application/octet-stream"; // Mặc định
        }
    }

    public Page<ImageUploadedDTO> getUploadedImages(Pageable pageable) {
        List<ImageUploadedDTO> result = new ArrayList<>();

        // Lấy danh sách file từ hai thư mục
        String thumbnailPath = FileUploadPath.THUMBNAIL_IMAGE_UPLOAD_PATH;
        String blogsImagePath = FileUploadPath.BLOGS_IMAGES_PATH;
        List<String> thumbnailFiles = getFilesFromDirectory(thumbnailPath);
        List<String> blogImageFiles = getFilesFromDirectory(blogsImagePath);

        // Lấy danh sách các tên file đã sử dụng trong blog content
        List<String> allAvatarUrl = userRepository.findAllAvatarUrl();
        List<Object[]> postData = postRepository.findAllContentAndThumbnails();
        List<String> blogContents = new ArrayList<>();
        List<String> thumbnailUrls = new ArrayList<>();
        List<String> thumbnailMobileUrls = new ArrayList<>();

        for (Object[] data : postData) {
            blogContents.add((String) data[0]);
            thumbnailUrls.add((String) data[1]);
            thumbnailMobileUrls.add((String) data[2]);
        }

        List<String> fileNames = new ArrayList<>();
        fileNames.addAll(thumbnailFiles);
        fileNames.addAll(blogImageFiles);

        List<String> dataCheck = new ArrayList<>();
        dataCheck.addAll(allAvatarUrl);
        dataCheck.addAll(blogContents);
        dataCheck.addAll(thumbnailUrls);
        dataCheck.addAll(thumbnailMobileUrls);

        List<String> usedFiles = extractUsedFiles(fileNames, dataCheck);

        // Xử lý các file trong thumbnail-image
        String pathThumbnailUrl = baseUrl + "/api/file/images" + FileUploadPath.THUMBNAIL_IMAGE_UPLOAD_FOLDER;
        for (String fileName : thumbnailFiles) {
            result.add(new ImageUploadedDTO(fileName, "Thumbnail", usedFiles.contains(fileName), pathThumbnailUrl + fileName));
        }

        // Xử lý các file trong blogs-image
        String pathBlogsUrl = baseUrl + "/api/file/images" + FileUploadPath.BLOGS_IMAGES_FOLDER;
        for (String fileName : blogImageFiles) {
            result.add(new ImageUploadedDTO(fileName, "Blogs", usedFiles.contains(fileName), pathBlogsUrl + fileName));
        }

        // Sử dụng Pageable để phân trang
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), result.size());
        List<ImageUploadedDTO> pagedResult = result.subList(start, end);

        return new PageImpl<>(pagedResult, pageable, result.size());
    }

    // Hàm lấy danh sách file từ thư mục
    private List<String> getFilesFromDirectory(String path) {
        File directory = new File(System.getProperty("user.dir") + path);
        List<String> fileList = new ArrayList<>();

        if (directory.exists() && directory.isDirectory()) {
            for (File file : Objects.requireNonNull(directory.listFiles())) {
                if (file.isFile() && isImageFile(file.getName())) {
                    fileList.add(file.getName());
                }
            }
        }
        return fileList;
    }

    private List<String> getMusicsFromDirectory(String path) {
        File directory = new File(System.getProperty("user.dir") + path);
        List<String> fileList = new ArrayList<>();

        if (directory.exists() && directory.isDirectory()) {
            for (File file : Objects.requireNonNull(directory.listFiles())) {
                if (file.isFile() && isMusicFile(file.getName())) {
                    fileList.add(file.getName());
                }
            }
        }
        return fileList;
    }

    private List<String> getAiModsFromDirectory(String path) {
        File directory = new File(System.getProperty("user.dir") + path);
        List<String> fileList = new ArrayList<>();

        if (directory.exists() && directory.isDirectory()) {
            for (File file : Objects.requireNonNull(directory.listFiles())) {
                if (file.isFile()) {
                    fileList.add(file.getName());
                }
            }
        }
        return fileList;
    }

    // Hàm kiểm tra file có phải ảnh không (định dạng phổ biến)
    private boolean isImageFile(String fileName) {
        String lowerCaseName = fileName.toLowerCase();
        return lowerCaseName.endsWith(".jpg") || lowerCaseName.endsWith(".jpeg") ||
                lowerCaseName.endsWith(".png") || lowerCaseName.endsWith(".gif");
    }

    private boolean isMusicFile(String fileName) {
        String lowerCaseName = fileName.toLowerCase();
        return lowerCaseName.endsWith(".mp3");
    }

    // Hàm trích xuất các file ảnh được sử dụng trong HTML
    private List<String> extractUsedFiles(List<String> fileNames, List<String> dataCheck) {
        List<String> usedFiles = new ArrayList<>();

        // Duyệt qua từng content trong danh sách
        for (String data : dataCheck) {
            if (Objects.nonNull(data)) {
                // Kiểm tra tên file có xuất hiện trong content hay không
                for (String fileName : fileNames) {
                    if (data.contains(fileName)) {
                        // Nếu file đã có trong content thì thêm vào danh sách usedFiles
                        if (!usedFiles.contains(fileName)) {
                            usedFiles.add(fileName);
                        }
                    }
                }
            }
        }

        return usedFiles;
    }

    public void fileService(String imageType, String fileName) {
        String UPLOAD_DIR = System.getProperty("user.dir") + FileUploadPath.BLOGS_IMAGES_PATH;
        if (Objects.equals(imageType, FileType.THUMBNAIL_IMAGE)) {
            UPLOAD_DIR = System.getProperty("user.dir") + FileUploadPath.THUMBNAIL_IMAGE_UPLOAD_PATH;
        }

        // Kiểm tra xem thư mục có tồn tại không
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            throw new BadRequestAlertException("Image delete not exists", "Image", "imageDeleteNotExists");
        }

        // Tìm file trong thư mục
        File targetFile = new File(dir, fileName);
        if (!targetFile.exists()) {
            throw new BadRequestAlertException("Image delete not exists", "Image", "imageDeleteNotExists");
        }

        try {
            // Xóa file
            boolean deleted = targetFile.delete();
            if (!deleted) {
                throw new BadRequestAlertException("Delete image failed", "Image", "deleteImageFailed");
            }
        } catch (Exception e) {
            // Xử lý ngoại lệ
            throw new BadRequestAlertException("Delete image failed", "Image", "deleteImageFailed");
        }
    }

    public Page<MusicDTO> getMusics(Pageable pageable) {
        List<MusicDTO> musicDTOS = new ArrayList<>();
        List<String> musicFiles = getMusicsFromDirectory(FileUploadPath.MUSIC_PATH);
        for (String fileName : musicFiles) {
            MusicDTO musicDTO = new MusicDTO();
            musicDTO.setFileName(fileName);
            musicDTO.setPath(FileUploadPath.MUSIC_PATH + fileName);
            musicDTOS.add(musicDTO);
        }

        // Sử dụng Pageable để phân trang
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), musicDTOS.size());
        List<MusicDTO> pagedResult = musicDTOS.subList(start, end);

        return new PageImpl<>(pagedResult, pageable, musicDTOS.size());
    }

    public Page<AIModDTO> getAIMods(Pageable pageable) {
        List<AIModDTO> aiModDTOS = new ArrayList<>();
        List<String> musicFiles = getAiModsFromDirectory(FileUploadPath.AI_MODS_PATH);
        for (String fileName : musicFiles) {
            AIModDTO aiModDTO = new AIModDTO();
            aiModDTO.setFileName(fileName);
            aiModDTO.setPath(FileUploadPath.AI_MODS_PATH + fileName);
            aiModDTOS.add(aiModDTO);
        }

        // Sử dụng Pageable để phân trang
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), aiModDTOS.size());
        List<AIModDTO> pagedResult = aiModDTOS.subList(start, end);

        return new PageImpl<>(pagedResult, pageable, aiModDTOS.size());
    }

    public ResponseEntity<Resource> downloadFile(String path) {
        try {
            // Lấy đường dẫn file
            Path filePath = Paths.get(System.getProperty("user.dir") + path).toAbsolutePath();
            File file = filePath.toFile();

            // Kiểm tra file có tồn tại không
            if (!file.exists() || !file.isFile()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(null);
            }

            // Chuẩn bị resource để trả về
            Resource resource = new FileSystemResource(file);

            // Thiết lập header để tải file
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
}
