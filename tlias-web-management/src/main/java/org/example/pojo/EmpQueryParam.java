package org.example.pojo;


import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

//用来接受前端信息的类
@Data
public class EmpQueryParam {
    private  Integer page = 1;
    private  Integer pageSize = 10;
    private  String name;
    private  Integer gender;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate begin;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end;
}
