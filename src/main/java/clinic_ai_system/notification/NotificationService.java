package clinic_ai_system.notification;
import clinic_ai_system.ai.AIMessageService;
import clinic_ai_system.entity.Appointment;
import clinic_ai_system.entity.MessageLog;
import clinic_ai_system.repository.MessageLogRepository;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Value("${twilio.sid}")
    private String sid;

    @Value("${twilio.token}")
    private String token;

    @Value("${twilio.whatsapp.from}")
    private String from;

    @Value("${twilio.whatsapp.to}")
    private String to;

    private final AIMessageService aiService;

    @Autowired
    private MessageLogRepository messageLogRepository;

    public NotificationService(AIMessageService aiService) {
        this.aiService = aiService;
    }

    public void sendReminder(Appointment appt) {

        Twilio.init(sid, token);

        String message = aiService.generateMessage("Patient", appt.getPredictionScore());

        Message.creator(
                new com.twilio.type.PhoneNumber(to),
                new com.twilio.type.PhoneNumber(from),
                message
        ).create();

        // 🔥 STORE MESSAGE
        MessageLog log = new MessageLog();
        log.setPatientId(appt.getPatientId());
        log.setAppointmentId(appt.getId());
        log.setMessage(message);
        log.setPredictionScore(appt.getPredictionScore());
        log.setSent(true);

        messageLogRepository.save(log);

        System.out.println("✅ WhatsApp Sent: " + message);
    }
}