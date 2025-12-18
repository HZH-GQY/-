package org.example.service;

import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.PageResult;
import org.springframework.stereotype.Service;

import java.util.List;


public interface ClazzService {
    PageResult<Clazz> page(ClazzQueryParam param);

    void delete(Integer id);



    void save(Clazz clazz);

    Clazz getInfo(Integer id);

    void update(Clazz clazz);

    List<Clazz> list();
}
