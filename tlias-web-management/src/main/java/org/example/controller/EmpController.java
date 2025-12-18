package org.example.controller;


import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.swing.plaf.PanelUI;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/emps")
public class EmpController {

    @Autowired
    private EmpService empService;

    /*@GetMapping()
    public Result page(@RequestParam(defaultValue = "1")Integer page,//RequestParam为设置默认值
                       @RequestParam(defaultValue = "10")Integer pageSize,
                       String name, Integer gender,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end){
        log.info("查询请求参数： {}, {}, {}, {}, {}, {}", page, pageSize, name, gender, begin, end);
        PageResult<Emp> pageResult = empService.page(page,pageSize,name,gender,begin,end);
        return Result.success(pageResult);
    }*/

    @GetMapping()
    public Result page(EmpQueryParam empQueryParam){
        log.info("查询请求参数： {}", empQueryParam);
        PageResult<Emp> pageResult = empService.page(empQueryParam);
        return Result.success(pageResult);
    }

    @PostMapping()
    public Result save(@RequestBody Emp emp){
        log.info("添加成员：{}",emp);
        empService.save(emp);
        return Result.success();
    }

    //2.删除员工
    @DeleteMapping()
    public Result delete(@RequestParam List<Integer> ids){
        log.info("根据id批量删除员工：{}",ids);
        empService.delete(ids);
        return Result.success();
    }

    //3.查询回显
    @GetMapping("/{id}")//路径参数
    public Result getInfo(@PathVariable Integer id){
        log.info("查询的id: {}", id);
        Emp emp = empService.getInfo(id);
        return Result.success(emp);
    }
    //4.修改员工
    @PutMapping()
    public Result update(@RequestBody Emp emp){
        log.info("修改员工信息：{}",emp);
        empService.update(emp);
        return Result.success();
    }
    //5.查询所有员工
    @GetMapping("/list")
    public Result list(){
        log.info("查询所有员工信息：");
        List<Emp> listEmp = empService.list();
        return Result.success(listEmp);
    }

}
