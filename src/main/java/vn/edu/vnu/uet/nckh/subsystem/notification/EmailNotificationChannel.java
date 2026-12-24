package vn.edu.vnu.uet.nckh.subsystem.notification;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
class EmailNotificationChannel {
    private final JavaMailSender mail;

    EmailNotificationChannel(JavaMailSender mail) {
        this.mail = mail;
    }

    void sendEmail(String to, String subject, String content) {
        var email = new SimpleMailMessage();
        email.setFrom("nckh@uet.demo");
        email.setTo(to);
        email.setSubject(subject);
        email.setText(content);
        mail.send(email);
    }
}
