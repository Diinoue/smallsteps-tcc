package com.smallsteps.smallsteps.controller;

import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.smallsteps.smallsteps.dto.DashboardDTOResponse;
import com.smallsteps.smallsteps.security.AuthenticatedUserService;
import com.smallsteps.smallsteps.service.DashboardService;

@CrossOrigin
@RestController
@RequestMapping("/screen")
public class ScreenController {

    private final DashboardService dashboardService;
    private final AuthenticatedUserService authenticatedUserService;

    public ScreenController(DashboardService dashboardService, AuthenticatedUserService authenticatedUserService) {
        this.dashboardService = dashboardService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/dashboard")
    public DashboardDTOResponse getMyDashboard(Authentication authentication) {
        try {
            int idUsuario = authenticatedUserService.getCurrentUserId(authentication);
            return dashboardService.getDashboard(idUsuario);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
