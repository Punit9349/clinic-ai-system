package clinic_ai_system.service;

import clinic_ai_system.ai.PredictionService;
import clinic_ai_system.entity.Appointment;
import clinic_ai_system.notification.NotificationService;
import clinic_ai_system.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository repo;

    @Autowired
    private PredictionService predictionService;

    @Autowired
    private NotificationService notificationService;

    public Appointment create(Appointment appt) {

        appt.setStatus("BOOKED");

        double score = predictionService.predict(
                appt.getPatientId(),
                appt.getAppointmentTime()
        );

        appt.setPredictionScore(score);

        repo.save(appt);

        // 🔥 Smart trigger
        if(score > 0.5) {
            notificationService.sendReminder(appt);
        }

        return appt;
    }

    public void markAsMissed(Long appointmentId) {

        Appointment appt = repo.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        appt.setStatus("MISSED");
        repo.save(appt);
    }
}