package com.rankhangtola.backend.mapper;

import com.rankhangtola.backend.entity.Image;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ImageMapper {
    int insert(Image image);
    int update(Image image);
    int deleteById(Long id);
    Image selectById(Long id);
    List<Image> selectByProjectId(Long projectId);
    int batchUpdate(List<Image> images);
}