package com.rankhangtola.backend.entity;

import lombok.Data;
import java.util.Date;

@Data
public class RankProject {
    private Long id;
    private String name;
    private String description;
    private Date createTime;
    private Date updateTime;
}