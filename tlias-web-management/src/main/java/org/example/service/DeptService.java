package org.example.service;

import org.example.pojo.Dept;

import java.util.List;

public interface DeptService {
    List<Dept> findAll();

    //根据id删除部门
    void deleteById(Integer id);

    //添加部门
    void add(Dept dept);

    Dept getById(Integer id);

    void updateById(Dept dept);
}
