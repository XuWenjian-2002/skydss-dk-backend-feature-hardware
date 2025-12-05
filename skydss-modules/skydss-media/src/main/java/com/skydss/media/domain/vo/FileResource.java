package com.skydss.media.domain.vo;

import lombok.Data;
import org.springframework.core.io.Resource;

@Data
public class FileResource {
    private String fileName;
    private Resource resource;
}
