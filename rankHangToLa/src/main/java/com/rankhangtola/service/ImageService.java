package com.rankhangtola.backend.service;

import com.rankhangtola.backend.entity.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImageService {
    List<Image> uploadImages(MultipartFile[] files, Long projectId);
    Image saveImage(Image image);
    int updateImage(Image image);
    int deleteImage(Long id);
    Image getImageById(Long id);
    List<Image> getImagesByProjectId(Long projectId);
    int batchUpdateImages(List<Image> images);
}