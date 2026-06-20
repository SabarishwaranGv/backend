package com.matrimony.match_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);
    private static final String USER_SERVICE_URL = "http://localhost:9090/user-service/api/users/all";

    @Autowired
    private RestTemplate restTemplate;

    public List<Map<String, Object>> findMatches(String username, String interest, String occupation, String city, String fullName) {
        List<Map<String, Object>> allUsers;
        try {
            allUsers = restTemplate.getForObject(USER_SERVICE_URL, List.class);
        } catch (Exception e) {
            log.error("Failed to fetch users: {}", e.getMessage());
            return Collections.emptyList();
        }

        if (allUsers == null || allUsers.isEmpty()) return Collections.emptyList();


        String myGender = allUsers.stream()
                .filter(u -> username.equalsIgnoreCase((String) u.get("username")))
                .map(u -> (String) u.get("gender"))
                .findFirst().orElse("");

        return allUsers.stream()
                .filter(u -> !username.equalsIgnoreCase((String) u.get("username"))) 
                .filter(u -> isOppositeGender(myGender, (String) u.get("gender")))   
                .map(candidate -> {
                    Map<String, Object> match = new HashMap<>(candidate);
                    int score = calculate100PointScore(candidate, interest, occupation, city, fullName);
                    match.put("matchScore", score);
                    return match;
                })
                .filter(m -> (int) m.get("matchScore") > 0)
                .sorted((a, b) -> (Integer) b.get("matchScore") - (Integer) a.get("matchScore"))
                .collect(Collectors.toList());
    }

    private boolean isOppositeGender(String me, String them) {
        if (me.equalsIgnoreCase("Male")) return "Female".equalsIgnoreCase(them);
        if (me.equalsIgnoreCase("Female")) return "Male".equalsIgnoreCase(them);
        return false; 
    }

    private int calculate100PointScore(Map<String, Object> cand, String myInt, String myOcc, String myCity, String myName) {
        int score = 0;

        if (cand.get("photo") != null && !((String) cand.get("photo")).isEmpty()) score += 10;
        if (cand.get("bioPdf") != null && !((String) cand.get("bioPdf")).isEmpty()) score += 10;

        if (myOcc != null && myOcc.equalsIgnoreCase((String) cand.get("occupation"))) score += 20;

        if (myCity != null && myCity.equalsIgnoreCase((String) cand.get("city"))) score += 20;

        String candInt = (String) cand.get("interests");
        if (candInt != null && myInt != null) {
            for (String s : myInt.toLowerCase().split(",")) {
                if (candInt.toLowerCase().contains(s.trim())) {
                    score += 20; break;
                }
            }
        }

        String candName = (String) cand.get("fullName");
        if (myName != null && candName != null) {
            String n1 = myName.toLowerCase().trim();
            String n2 = candName.toLowerCase().trim();
            if (n1.startsWith(n2.substring(0, Math.min(3, n2.length()))) || 
                n2.startsWith(n1.substring(0, Math.min(3, n1.length())))) {
                score += 20;
            }
        }

        return score;
    }
}