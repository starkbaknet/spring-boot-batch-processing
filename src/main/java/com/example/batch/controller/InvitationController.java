package com.example.batch.controller;

import com.example.batch.dto.StudentInvitationRequest;
import com.example.batch.model.Course;
import com.example.batch.service.CourseService;
import com.example.batch.service.InvitationBatchService;
import com.example.batch.service.StudentCourseInvitationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invitations")
@RequiredArgsConstructor
@Slf4j
public class InvitationController {

    private final InvitationBatchService batchService;
    private final StudentCourseInvitationService invitationService;
    private final CourseService courseService;

    @PostMapping("/batch")
    public ResponseEntity<String> sendBatchInvitations(@RequestBody StudentInvitationRequest request) {
        try {
            log.info("Received batch invitation request for course {} with {} emails", 
                     request.getCourseId(), request.getEmails().size());
            
            batchService.processBatchInvitations(request);
            return ResponseEntity.ok("Batch invitation process started successfully");
        } catch (Exception e) {
            log.error("Failed to process batch invitations", e);
            return ResponseEntity.badRequest().body("Failed to process batch invitations: " + e.getMessage());
        }
    }

    @PostMapping("/single")
    public ResponseEntity<String> sendSingleInvitation(@RequestBody StudentInvitationRequest request) {
        try {
            log.info("Received single invitation request for course {} with {} emails", 
                     request.getCourseId(), request.getEmails().size());
            
            invitationService.sendInvitations(request);
            return ResponseEntity.ok("Invitations sent successfully");
        } catch (Exception e) {
            log.error("Failed to send invitations", e);
            return ResponseEntity.badRequest().body("Failed to send invitations: " + e.getMessage());
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<String> validateInvitation(
            @RequestParam String invitationCode,
            @RequestParam String email,
            @RequestParam Long courseId) {
        try {
            boolean isValid = invitationService.validateInvitationByCode(invitationCode, email, courseId);
            return ResponseEntity.ok("Invitation validated and course enrollment completed");
        } catch (Exception e) {
            log.error("Failed to validate invitation", e);
            return ResponseEntity.badRequest().body("Failed to validate invitation: " + e.getMessage());
        }
    }
}
