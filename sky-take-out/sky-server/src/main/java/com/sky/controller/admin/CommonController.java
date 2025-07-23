package com.sky.controller.admin;


import com.sky.result.Result;
import com.sky.utils.AliossUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 通用功能管理
 */
@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用功能相关接口")
@Slf4j
public class CommonController {
    @Autowired
    private AliossUtils alossUtils;

    @PostMapping("/upload")
    @ApiOperation("文件上传")
    public Result<String> upload(MultipartFile file) throws IOException {
        log.info("file:{}",file);
        String url = alossUtils.upload(file);
        log.info("url:{}",url);
        return Result.success(url);
    }
}
