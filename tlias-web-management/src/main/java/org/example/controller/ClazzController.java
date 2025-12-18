package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.*;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/clazzs")
public class ClazzController {

    @Autowired
    private ClazzService clazzService;


    //1.班级的分页查询
    @GetMapping()
    public Result list(ClazzQueryParam param){
        log.info("班级列表查询： {}", param);
        PageResult<Clazz> pageResult = clazzService.page(param);
        return Result.success(pageResult);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id){
        log.info("删除班级的id:{}",id);
        clazzService.delete(id);
        return Result.success();
    }
    //2.添加班级
    @PostMapping()
    public Result save(@RequestBody Clazz clazz){
        log.info("添加班级的信息：{}", clazz);
        clazzService.save(clazz);
        return Result.success();
    }
    //4.根据id查询
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        log.info("查询的id为：{}",id);
        Clazz clazz = clazzService.getInfo(id);
        return Result.success(clazz);
    }
    //5.修改班级
    @PutMapping()
    public Result update(@RequestBody Clazz clazz){
        log.info("修改班级的信息：{}", clazz);
        clazzService.update(clazz);
        return Result.success();
    }

    //6.查询所有班级
    @GetMapping("/list")
    public Result list(){
        log.info("查询所有班级");
        List<Clazz> listClazz = clazzService.list();
        return Result.success(listClazz);
    }


}

