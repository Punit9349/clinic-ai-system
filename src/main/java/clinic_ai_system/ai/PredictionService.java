package clinic_ai_system.ai;

import clinic_ai_system.entity.Patient;
import clinic_ai_system.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PredictionService {

    @Autowired
    private PatientRepository patientRepository;

    public double predict(Long patientId, LocalDateTime time) {

        Patient patient = patientRepository.findById(patientId)
                .orElse(null);

        double score = 0.0;

        int hour = time.getHour();

        // Time-based risk
        if(hour < 10) score += 0.3;
        if(hour > 18) score += 0.2;

        // Behavior-based risk
        if(patient != null) {
            if(patient.getNoShowCount() >= 2) score += 0.4;
            if(patient.getAge() < 25) score += 0.1;
        }

        return Math.min(score, 1.0);
    }
}