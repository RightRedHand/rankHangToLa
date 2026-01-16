package com.rankhangtola.backend.service.impl;

import com.rankhangtola.backend.entity.Image;
import com.rankhangtola.backend.mapper.ImageMapper;
import com.rankhangtola.backend.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ImageServiceImpl implements ImageService {

    @Autowired
    private ImageMapper imageMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Override
    public List<Image> uploadImages(MultipartFile[] files, Long projectId) {
        List<Image> images = new ArrayList<>();
        
        // 创建上传目录
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                try {
                    // 生成唯一文件名
                    String originalFilename = file.getOriginalFilename();
                    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                    String fileName = UUID.randomUUID().toString() + extension;
                    
                    // 保存文件
                    File dest = new File(uploadPath + fileName);
                    file.transferTo(dest);
                    
                    // 创建Image对象
                    Image image = new Image();
                    image.setFileName(originalFilename);
                    image.setFilePath(dest.getAbsolutePath());
                    image.setFileUrl("/api/image/" + fileName);
                    image.setProjectId(projectId);
                    image.setRankLevel(null);
                    image.setPosition(null);
                    image.setRowPosition(null);
                    image.setIsInRank(false);
                    
                    // 保存到数据库
                    imageMapper.insert(image);
                    images.add(image);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return images;
    }

    @Override
    public Image saveImage(Image image) {
        imageMapper.insert(image);
        return image;
    }

    @Override
    public int updateImage(Image image) {
        return imageMapper.update(image);
    }

    @Override
    public int deleteImage(Long id) {
        // 先获取图片信息
        Image image = imageMapper.selectById(id);
        if (image != null) {
            // 删除文件
            File file = new File(image.getFilePath());
            if (file.exists()) {
                file.delete();
            }
            // 删除数据库记录
            return imageMapper.deleteById(id);
        }
        return 0;
    }

    @Override
    public Image getImageById(Long id) {
        return imageMapper.selectById(id);
    }

    @Override
    public List<Image> getImagesByProjectId(Long projectId) {
        return imageMapper.selectByProjectId(projectId);
    }

    @Override
    public int batchUpdateImages(List<Image> images) {
        return imageMapper.batchUpdate(images);
    }
}