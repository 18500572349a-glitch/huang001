package com.example.demo001.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.entity.Report;

public interface ReportService {

    Report createProductReport(Long userId, Long productId, String reason, String detail);

    Page<Report> getReports(Integer status, int page, int size);

    long countByStatus(Integer status);

    Report getById(Long id);

    boolean handleReport(Long id, Integer status, String handleNote, Long adminId);
}
