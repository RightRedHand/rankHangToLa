package com.rankhangtola.backend.mapper;

import com.rankhangtola.backend.entity.RankProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RankProjectMapper {
    int insert(RankProject project);
    int update(RankProject project);
    int deleteById(Long id);
    RankProject selectById(Long id);
    List<RankProject> selectAll();
}