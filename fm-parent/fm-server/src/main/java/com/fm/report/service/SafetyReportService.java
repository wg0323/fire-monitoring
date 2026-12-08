package com.fm.report.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fm.report.dto.SafetyReportQueryDTO;
import com.fm.report.dto.SafetyReportSaveDTO;
import com.fm.report.entity.SafetyReport;
import com.fm.report.vo.SafetyReportVO;

/**
 * 安全报告服务。
 */
public interface SafetyReportService extends IService<SafetyReport> {

    Page<SafetyReportVO> page(SafetyReportQueryDTO query);

    Long create(SafetyReportSaveDTO request);

    void delete(Long id);
}
