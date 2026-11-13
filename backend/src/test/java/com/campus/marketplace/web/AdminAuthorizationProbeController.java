package com.campus.marketplace.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Test-only stand-in. Production administrator routes are not implemented.
 */
@RestController
public class AdminAuthorizationProbeController {

    @GetMapping("/api/admin/probe")
    Map<String, Boolean> probe() {
        return Map.of("authorized", true);
    }
}
