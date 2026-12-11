package com.vulnfollowup.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vulnfollowup.dao.DashboardJdbcDao;
import com.vulnfollowup.dto.DashboardDtos.DashboardSummaryResponse;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final DashboardJdbcDao dashboardJdbcDao;

  public DashboardController(DashboardJdbcDao dashboardJdbcDao) {
    this.dashboardJdbcDao = dashboardJdbcDao;
  }

  @GetMapping("/summary")
  public DashboardSummaryResponse obtenerResumen() {
    return dashboardJdbcDao.obtenerResumenDashboard();
  }
}
