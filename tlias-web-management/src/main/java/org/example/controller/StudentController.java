package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.*;
import org.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/students")
@RestController
public class StudentController {

    @Autowired
    private StudentService studentService;


  //1.列表所有学生
    @GetMapping()
    public Result list(StudentQueryParam studentQueryParam){
        log.info("学生列表查询：{}",studentQueryParam);
        PageResult<Student> ListStudent = studentService.list(studentQueryParam);
       return Result.success(ListStudent);
    }
    //2.添加学生
    @PostMapping()
    public Result save(@RequestBody Student student){
        log.info("添加学生信息：{}",student);
        studentService.add(student);
        return Result.success();
    }
    //3.根据id查询
    @GetMapping("/{id}")
    public Result getById(@PathVariable String id){
        log.info("根据id查询：{}",id);
        Student student = studentService.find(id);
       return Result.success(student);
    }
    //4.修改学生信息
    @PutMapping()
    public Result update(@RequestBody Student student){
        log.info("修改学生的信息：{}",student);
        studentService.update(student);
        return Result.success();
    }
    //5.批量删除学生
    @DeleteMapping("/{ids}")
    public Result delete(@PathVariable List<Integer> ids){
        log.info("删除的学生的id：{}",ids);
        studentService.delete(ids);
        return Result.success();
    }
    //6.违纪处理
     @PutMapping("/violation/{id}/{score}")
    public Result updateViolation(@PathVariable Integer id, @PathVariable Integer score){
        log.info("违纪处理的学号和分数：{}，{}",id,score);
        studentService.action(id,score);
        return Result.success();
     }
}
