package com.rankhangtola.backend.entity;

import lombok.Data;

@Data
public class Image {
    private Long id;
    private String fileName;
    private String filePath;
    private String fileUrl;
    private Long projectId;
    private Integer rankLevel;
    private Integer position;
    private Integer rowPosition;
    private Boolean isInRank;
}