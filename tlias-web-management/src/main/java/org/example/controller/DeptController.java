package org.example.controller;


import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.example.pojo.Dept;
import org.example.pojo.Result;
import org.example.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/depts")
@RestController
public class DeptController {

    @Autowired
    private DeptService deptService;


    //@RequestMapping(value = "/depts",method = RequestMethod.GET)//method用来指定请求方式的
    @GetMapping
    public Result list(){
        //System.out.println("查询所有的部门数据");
        log.info("查询所有的部门数据");
        List<Dept> deptList = deptService.findAll();
        return Result.success(deptList);
    }

    /*@DeleteMapping("/depts")
    public Result delete(@RequestParam(value = "id",required = false) Integer deptId){
        System.out.println("删除的部门:" + deptId);
        return Result.success();
    }*/

    //当前端传递的请求参数名与服务器端方法的形参名一致，可省区RequestParam
    @DeleteMapping
    public Result delete( Integer id) {
        //System.out.println("删除的部门:" + id);
        log.info("删除的部门:{}",id);
        deptService.deleteById(id);
        return Result.success();
    }

    @PostMapping
    public Result save(@RequestBody Dept dept){//RequestBody为接受一个json格式的数据
        //System.out.println("新加部门：" + dept);
        log.info("添加的部门{}",dept);
        deptService.add(dept);
        return Result.success();
    }

    @GetMapping("/{id}")//路径参数
    public Result getInfo (@PathVariable Integer id){//当前端传递的请求参数名与服务器端方法的形参名一致，可省区PathVariable里的id
        //System.out.println("根据部门查询id:" + id);
        log.info("查询部门id：{}",id);
        Dept dept = deptService.getById(id);
        return Result.success(dept);
    }

    @PutMapping
    public Result update(@RequestBody Dept dept){
        //System.out.println("修改的部门：" + dept);
        log.info("修改的部门：{}",dept);
        deptService.updateById(dept);
        return Result.success();
    }
}
