package com.mihir.taskTracker.controller;

import com.mihir.taskTracker.dto.InfoDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
@RequiredArgsConstructor
public class InfoController {

    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    @GetMapping
    public ResponseEntity<InfoDTO> getInfo() {
        InfoDTO info = new InfoDTO(appName, appVersion);
        return ResponseEntity.ok(info);
    }
}

