package org.example.service;

import org.example.pojo.PageResult;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;

import java.util.List;

public interface StudentService {
    PageResult<Student> list(StudentQueryParam studentQueryParam);

    void add(Student student);

    Student find(String id);

    void update(Student student);

    void delete(List<Integer> ids);

    void action(Integer id, Integer score);
}
