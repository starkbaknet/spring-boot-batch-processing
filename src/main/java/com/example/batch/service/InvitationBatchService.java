package com.example.batch.service;

import com.example.batch.dto.StudentInvitationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvitationBatchService {

    private final JobLauncher jobLauncher;
    private final Job studentInvitationJob;

    public void processBatchInvitations(StudentInvitationRequest request) {
        try {
            log.info("Starting batch processing for {} emails to course {}", 
                     request.getEmails().size(), request.getCourseId());
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .addLong("courseId", request.getCourseId())
                    .addString("emails", String.join(",", request.getEmails()))
                    .toJobParameters();

            jobLauncher.run(studentInvitationJob, jobParameters);
            
            log.info("Batch job launched successfully");
        } catch (Exception e) {
            log.error("Failed to launch batch job", e);
            throw new RuntimeException("Failed to process batch invitations", e);
        }
    }
}
