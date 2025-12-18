package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Result;
import org.example.utils.AliyunOSSOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@RestController

public class UploadController {
    //本地磁盘存储
    /*@PostMapping("/upload")
    public Result upload(String username,Integer age,MultipartFile file) throws IOException {
        log.info("上传文件: {},{},{} " ,username,age,file);
            //1.获取原来的文件名
            String originalFilename = file.getOriginalFilename();
            //2.获取文件的后缀，用字符串的截取
            originalFilename = originalFilename.substring(originalFilename.lastIndexOf("."));
            //3.利用UUID产生新的字符串拼接后缀
            String newFileName = UUID.randomUUID().toString()+"."+originalFilename;
            //4.保存文件
            file.transferTo(new File("D:/images/"+newFileName));
            return Result.success();
    }*/

    //阿里云oss存储
    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;
    @PostMapping("/upload")
    public Result upload(MultipartFile file) throws Exception {
        log.info("文件上传：{}", file.getOriginalFilename());
        String upload = aliyunOSSOperator.upload(file.getBytes(), file.getOriginalFilename());
        log.info("文件上传OSS： url: {}", upload);
        return Result.success(upload);
    }
}
