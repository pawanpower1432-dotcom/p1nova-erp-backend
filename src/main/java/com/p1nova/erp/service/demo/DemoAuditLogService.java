package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoAuditLogDTO;
import java.util.List;

public interface DemoAuditLogService {

    List<DemoAuditLogDTO> getAllDemoAuditLogs();

    DemoAuditLogDTO getDemoAuditLogById(Long id);
}