package com.example.batch.service;

import com.example.batch.dto.StudentInvitationRequest;
import com.example.batch.model.Course;
import com.example.batch.model.StudentCourseInvitation;
import com.example.batch.model.User;
import com.example.batch.repository.StudentCourseInvitationRepository;
import com.example.batch.repository.UserRepository;
import com.example.batch.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentCourseInvitationService {

    private final StudentCourseInvitationRepository invitationRepository;
    private final EmailService emailService;
    private final CourseService courseService;
    private final UserRepository userRepository;

    public void sendInvitations(StudentInvitationRequest request) {
        validateInvitationRequest(request);
        Course course = courseService.getCourse(request.getCourseId());

        for (String email : request.getEmails()) {
            try {
                processSingleInvitation(email.trim(), request.getCourseId(), course);
            } catch (Exception ex) {
                log.error("Failed to send invitation to: {}", email, ex);
                throw new RuntimeException("Failed to send invitation to: " + email, ex);
            }
        }
    }

    public StudentCourseInvitation processSingleInvitation(String email, Long courseId, Course course) {
        validateInvitationEmailRequest(email);
        log.info("Processing invitation for email: {}", email);

        try {
            if (course == null && courseId != null) {
                course = courseService.getCourse(courseId);
            }
            if (course == null) {
                throw new RuntimeException("Course not found");
            }

            User student = userRepository.findByEmailIgnoreCase(email);
            Optional<StudentCourseInvitation> existingInvitationOpt = findExistingInvitation(email, course.getId());

            StudentCourseInvitation result;
            if (existingInvitationOpt.isPresent()) {
                result = handleExistingInvitation(existingInvitationOpt.get(), course);
            } else {
                result = createAndSendNewInvitation(email.toLowerCase(), course.getId(), course);
            }

            // Note: Removed event publishing to minimize complexity
            log.info("Successfully processed invitation for: {}", email);
            return result;
        } catch (Exception ex) {
            log.error("Failed to process invitation for email: {}", email, ex);
            throw new RuntimeException("Failed to process invitation", ex);
        }
    }

    public void resendInvitation(Long invitationId) {
        StudentCourseInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new RuntimeException("Invitation not found"));

        if (invitation.getIsUsed()) {
            throw new RuntimeException("Invitation already used");
        }

        OffsetDateTime newExpiry = OffsetDateTime.now().plusDays(3);
        invitation.setExpiryDate(newExpiry);
        invitationRepository.save(invitation);

        Course course = courseService.getCourse(invitation.getCourseId());
        String formattedExpiryDate = formatExpiryDate(newExpiry);

        emailService.sendCourseInvitationEmail(
                invitation.getEmail(),
                invitation.getInvitationCode(),
                formattedExpiryDate,
                course
        );
    }

    public Page<StudentCourseInvitation> getUnusedInvitationsByCourseId(Long courseId, Pageable pageable) {
        return invitationRepository.findByCourseIdAndIsUsedFalse(courseId, pageable);
    }

    public boolean validateInvitationByCode(String invitationCode, String email, Long courseId) {
        Optional<StudentCourseInvitation> invitationOpt = invitationRepository
                .findByEmailIgnoreCaseAndCourseId(email, courseId);

        if (invitationOpt.isEmpty()) {
            throw new RuntimeException("Invalid invitation code or email");
        }

        StudentCourseInvitation invitation = invitationOpt.get();
        if (!invitation.getInvitationCode().equals(invitationCode)) {
            throw new RuntimeException("Invitation code does not match");
        }

        if (invitation.getExpiryDate().isBefore(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw new RuntimeException("Invitation code has expired");
        }

        if (invitation.getIsUsed()) {
            throw new RuntimeException("Invitation code has already been used");
        }

        invitation.setIsUsed(true);
        invitationRepository.save(invitation);

        Course course = courseService.getCourse(courseId);
        emailService.sendCourseWelcomeEmail(email, course);

        return true;
    }

    private void validateInvitationRequest(StudentInvitationRequest request) {
        if (request == null || request.getEmails() == null || request.getEmails().isEmpty()) {
            throw new RuntimeException("Invitation request is invalid or emails are empty");
        }
    }

    private void validateInvitationEmailRequest(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new RuntimeException("Email is invalid or empty");
        }
    }

    private Optional<StudentCourseInvitation> findExistingInvitation(String email, Long courseId) {
        return invitationRepository.findByEmailIgnoreCaseAndCourseId(email, courseId);
    }

    private StudentCourseInvitation handleExistingInvitation(StudentCourseInvitation existingInvitation, Course course) {
        if (!existingInvitation.getIsUsed()) {
            if (existingInvitation.getExpiryDate().isBefore(OffsetDateTime.now(ZoneOffset.UTC))) {
                return updateExpiredInvitation(existingInvitation, course);
            } else {
                resendActiveInvitation(existingInvitation, course);
                return existingInvitation;
            }
        }
        return existingInvitation;
    }

    private StudentCourseInvitation updateExpiredInvitation(StudentCourseInvitation existingInvitation, Course course) {
        String newCode = CodeGenerator.generateCode(6);
        OffsetDateTime newExpiryDate = OffsetDateTime.now(ZoneOffset.UTC).plusDays(7);
        existingInvitation.setInvitationCode(newCode);
        existingInvitation.setExpiryDate(newExpiryDate);
        invitationRepository.save(existingInvitation);
        sendInvitationEmail(existingInvitation.getEmail(), newCode, newExpiryDate, course);
        return existingInvitation;
    }

    private void resendActiveInvitation(StudentCourseInvitation existingInvitation, Course course) {
        sendInvitationEmail(existingInvitation.getEmail(), existingInvitation.getInvitationCode(),
                existingInvitation.getExpiryDate(), course);
    }

    private StudentCourseInvitation createAndSendNewInvitation(String email, Long courseId, Course course) {
        String invitationCode = CodeGenerator.generateCode(6);
        OffsetDateTime expiryDate = OffsetDateTime.now(ZoneOffset.UTC).plusDays(7);

        StudentCourseInvitation newInvitation = new StudentCourseInvitation();
        newInvitation.setEmail(email);
        newInvitation.setCourseId(courseId);
        newInvitation.setInvitationCode(invitationCode);
        newInvitation.setExpiryDate(expiryDate);
        newInvitation.setIsUsed(false);

        StudentCourseInvitation saved = invitationRepository.save(newInvitation);
        sendInvitationEmail(email, invitationCode, expiryDate, course);
        return saved;
    }

    private void sendInvitationEmail(String email, String invitationCode, OffsetDateTime expiryDate, Course course) {
        try {
            String formattedExpiryDate = formatExpiryDate(expiryDate);
            emailService.sendCourseInvitationEmail(email, invitationCode, formattedExpiryDate, course);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to send email", ex);
        }
    }

    private String formatExpiryDate(OffsetDateTime expiryDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");
        return expiryDate.format(formatter);
    }
}
