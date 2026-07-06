package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Report;
import com.example.demo001.mapper.ReportMapper;
import com.example.demo001.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Override
    public Report createProductReport(Long userId, Long productId, String reason, String detail) {
        Report report = new Report();
        report.setReportUserId(userId);
        report.setTargetType(TradeStatus.REPORT_TARGET_PRODUCT);
        report.setTargetId(productId);
        report.setReason(reason);
        report.setDetail(detail);
        report.setStatus(TradeStatus.REPORT_PENDING);
        report.setCreateTime(LocalDateTime.now());
        reportMapper.insert(report);
        return report;
    }

    @Override
    public Page<Report> getReports(Integer status, int page, int size) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        wrapper.orderByAsc(Report::getStatus).orderByDesc(Report::getCreateTime);
        return reportMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public long countByStatus(Integer status) {
        return reportMapper.selectCount(new LambdaQueryWrapper<Report>().eq(Report::getStatus, status));
    }

    @Override
    public Report getById(Long id) {
        return reportMapper.selectById(id);
    }

    @Override
    public boolean handleReport(Long id, Integer status, String handleNote, Long adminId) {
        return reportMapper.update(null, new LambdaUpdateWrapper<Report>()
                .eq(Report::getId, id)
                .set(Report::getStatus, status)
                .set(Report::getHandleNote, handleNote)
                .set(Report::getAdminId, adminId)
                .set(Report::getHandleTime, LocalDateTime.now())) > 0;
    }
}
