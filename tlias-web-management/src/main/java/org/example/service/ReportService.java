package org.example.service;

import org.example.pojo.JobOption;
import org.example.pojo.StudentOption;

import java.util.List;
import java.util.Map;

public interface ReportService {
    JobOption getEmpJobData();

    List<Map<String, Object>> getEmpGenderDate();

    StudentOption getStudentClazzData();

    List<Map<String, Object>> getStudentDegreeData();
}
