package com.rankhangtola.backend.controller;

import com.rankhangtola.backend.entity.Image;
import com.rankhangtola.backend.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/image")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @Value("${file.upload.path}")
    private String uploadPath;

    @PostMapping("/upload/{projectId}")
    public ResponseEntity<List<Image>> uploadImages(@PathVariable Long projectId, @RequestParam("files") MultipartFile[] files) {
        List<Image> images = imageService.uploadImages(files, projectId);
        return ResponseEntity.ok(images);
    }

    @GetMapping("/{fileName}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        Resource resource = new FileSystemResource(uploadPath + fileName);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + fileName);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    @PutMapping
    public ResponseEntity<Integer> updateImage(@RequestBody Image image) {
        int result = imageService.updateImage(image);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/batch")
    public ResponseEntity<Integer> batchUpdateImages(@RequestBody List<Image> images) {
        int result = imageService.batchUpdateImages(images);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> deleteImage(@PathVariable Long id) {
        int result = imageService.deleteImage(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Image>> getImagesByProjectId(@PathVariable Long projectId) {
        List<Image> images = imageService.getImagesByProjectId(projectId);
        return ResponseEntity.ok(images);
    }
}