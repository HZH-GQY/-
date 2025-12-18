package org.example.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.example.exception.BusinessException;
import org.example.mapper.ClazzMapper;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.Emp;
import org.example.pojo.PageResult;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ClazzServiceImpl implements ClazzService {

    @Autowired
    private ClazzMapper clazzMapper;


    @Override
    public PageResult<Clazz> page(ClazzQueryParam param) {
        PageHelper.startPage(param.getPage(), param.getPageSize());
        List<Clazz> list = clazzMapper.list(param);
        // 计算每个班级的 status
        LocalDate now = LocalDate.now();
        for (Clazz clazz : list) {
            LocalDate beginDate = clazz.getBeginDate();
            LocalDate endDate = clazz.getEndDate();

            if (now.isAfter(endDate)) {
                clazz.setStatus("已结课");
            } else if (now.isBefore(beginDate)) {
                clazz.setStatus("未开班");
            } else {
                clazz.setStatus("在读中");
            }
        }
        Page<Clazz> p = (Page<Clazz>) list;
        return new PageResult<Clazz>(p.getTotal(), p.getResult());
    }

    //根据id删除班级
    @Override
    public void delete(Integer id) {
        //1.判断班级里是否有学生
        int a = clazzMapper.countByClazzId(id);
        if (a > 0 ) {
            throw new BusinessException("对不起，该班级下有学生，不能直接删除");
        }
        clazzMapper.deleteById(id);
        //2.没有学生则删除，有学生则扔出异常
    }

    @Override
    public void save(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.insert(clazz);
    }

    @Override
    public Clazz getInfo(Integer id) {
         return clazzMapper.getInfoById(id);
    }

    @Override
    public void update(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.updateById(clazz);
    }

    @Override
    public List<Clazz> list() {
       return clazzMapper.findAll();
    }


}
