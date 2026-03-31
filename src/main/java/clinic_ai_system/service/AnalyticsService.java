package clinic_ai_system.service;

import clinic_ai_system.entity.Appointment;
import clinic_ai_system.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsService {

    @Autowired
    private AppointmentRepository repo;

    public long totalAppointments() {
        return repo.count();
    }

    public long totalMissed() {
        return repo.findAll().stream()
                .filter(a -> "MISSED".equals(a.getStatus()))
                .count();
    }

    public double noShowRate() {
        long total = totalAppointments();
        long missed = totalMissed();

        if (total == 0) return 0;

        return (double) missed / total;
    }
}