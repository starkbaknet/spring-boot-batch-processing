package com.example.batch.service;

import com.example.batch.model.Course;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    public void sendCourseInvitationEmail(String to, String invitationCode, String expiryDate, Course course) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Course Invitation: " + course.getTitle());
            message.setText(buildInvitationEmailContent(invitationCode, expiryDate, course));
            
            // For demo purposes, we'll just log instead of sending actual email
            log.info("Sending invitation email to: {}", to);
            log.info("Subject: {}", message.getSubject());
            log.info("Content: {}", message.getText());
            
            // Uncomment below to actually send emails (requires valid mail configuration)
            // mailSender.send(message);
            
        } catch (Exception e) {
            log.error("Failed to send invitation email to: {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    public void sendCourseWelcomeEmail(String to, Course course) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Welcome to " + course.getTitle());
            message.setText(buildWelcomeEmailContent(course));
            
            // For demo purposes, we'll just log instead of sending actual email
            log.info("Sending welcome email to: {}", to);
            log.info("Subject: {}", message.getSubject());
            log.info("Content: {}", message.getText());
            
            // Uncomment below to actually send emails (requires valid mail configuration)
            // mailSender.send(message);
            
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    private String buildInvitationEmailContent(String invitationCode, String expiryDate, Course course) {
        return String.format(
            "Dear Student,%n%n" +
            "You have been invited to join the course: %s%n%n" +
            "Course Description: %s%n%n" +
            "Your invitation code is: %s%n" +
            "This invitation expires on: %s%n%n" +
            "To accept this invitation, please use the invitation code in the application.%n%n" +
            "Best regards,%n" +
            "Course Team%n",
            course.getTitle(), course.getDescription(), invitationCode, expiryDate);
    }
    
    private String buildWelcomeEmailContent(Course course) {
        return String.format(
            "Dear Student,%n%n" +
            "Welcome to %s!%n%n" +
            "%s%n%n" +
            "We're excited to have you on board. You can now access all course materials and start learning.%n%n" +
            "Best regards,%n" +
            "Course Team%n",
            course.getTitle(), course.getDescription());
    }
}
