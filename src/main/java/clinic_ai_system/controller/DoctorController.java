package clinic_ai_system.controller;

import clinic_ai_system.entity.Doctor;
import clinic_ai_system.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    @Autowired
    private DoctorService service;

    @PostMapping
    public Doctor create(@RequestBody Doctor doctor) {
        return service.create(doctor);
    }

    @GetMapping
    public List<Doctor> getAll() {
        return service.getAll();
    }
}