package traistorm.aoedeblogbe.blogs.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import traistorm.aoedeblogbe.blogs.services.FileService;
import traistorm.aoedeblogbe.dtos.AIModDTO;
import traistorm.aoedeblogbe.dtos.ImageUploadedDTO;
import traistorm.aoedeblogbe.dtos.MusicDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

@RestController
@RequestMapping("/api/file")
public class FileEndpoint {
    Logger logger = LoggerFactory.getLogger(PostEndpoint.class);

    public FileService fileService;

    @Autowired
    public void setFileService(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload-file")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
                                             @RequestParam("type") String type) {
        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No file uploaded");
        }
        String fileUrl = fileService.uploadFile(file, type);
        if (Objects.nonNull(fileUrl)) {
            return new ResponseEntity<>(fileUrl, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/images/**")
    public ResponseEntity<?> getImage(HttpServletRequest request) {
        String imageType = request.getParameter("imageType");
        String fullPath = request.getRequestURI();
        String filePath = fullPath.substring("/api/file/images/".length());
        return fileService.getImage(filePath);
    }

    @GetMapping("/images/get-image-uploaded")
    public ResponseEntity<Page<ImageUploadedDTO>> getImageUploaded(@RequestParam Integer page,
                                                                   @RequestParam Integer size) {
        return new ResponseEntity<>(fileService.getUploadedImages(PageRequest.of(page, size)), HttpStatus.OK);
    }

    @GetMapping("/musics/get-musics")
    public ResponseEntity<Page<MusicDTO>> getMusics(@RequestParam Integer page,
                                                    @RequestParam Integer size) {
        return new ResponseEntity<>(fileService.getMusics(PageRequest.of(page, size)), HttpStatus.OK);
    }

    @GetMapping("/mods/get-ai-mods")
    public ResponseEntity<Page<AIModDTO>> getAIMods(@RequestParam Integer page,
                                                    @RequestParam Integer size) {
        return new ResponseEntity<>(fileService.getAIMods(PageRequest.of(page, size)), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @PostMapping("/delete-image")
    public void deleteFile(@RequestParam("imageType") String imageType,
                           @RequestParam("fileName") String fileName) {
        logger.info("Call Api delete image {}", fileName);
        fileService.fileService(imageType, fileName);
    }

    @GetMapping("/download-file")
    public ResponseEntity<Resource> downloadFile(@RequestParam String path) {
        return fileService.downloadFile(path);
    }
}
