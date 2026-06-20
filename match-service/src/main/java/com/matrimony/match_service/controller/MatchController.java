package com.matrimony.match_service.controller;

import com.matrimony.match_service.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches") // Gateway handles path proxy matching at /match-service/api/matches/**
public class MatchController {

    @Autowired
    private MatchService matchService;

    @GetMapping("/find")
    public ResponseEntity<List<Map<String, Object>>> getSmartMatches(
            @RequestParam String username,
            @RequestParam(required = false) String interest,
            @RequestParam(required = false) String occupation,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false, defaultValue = "0") int age) {

        return ResponseEntity.ok(matchService.findMatches(username, interest, occupation, city, fullName));
    }
}