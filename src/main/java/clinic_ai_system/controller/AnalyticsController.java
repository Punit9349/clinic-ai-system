package clinic_ai_system.controller;

import clinic_ai_system.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService service;

    @GetMapping
    public Map<String, Object> getStats() {
        return Map.of(
                "totalAppointments", service.totalAppointments(),
                "missedAppointments", service.totalMissed(),
                "noShowRate", service.noShowRate()
        );
    }
}