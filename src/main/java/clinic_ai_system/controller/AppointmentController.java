package clinic_ai_system.controller;

import clinic_ai_system.entity.Appointment;
import clinic_ai_system.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService service;

    @PostMapping
    public Appointment create(@RequestBody Appointment appt) {
        return service.create(appt);
    }

    @PutMapping("/{id}/missed")
    public String markMissed(@PathVariable Long id) {
        service.markAsMissed(id);
        return "Marked as MISSED";
    }
}