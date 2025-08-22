package com.example.batch.config;

import com.example.batch.model.Course;
import com.example.batch.model.StudentCourseInvitation;
import com.example.batch.service.CourseService;
import com.example.batch.service.StudentCourseInvitationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableBatchProcessing
@RequiredArgsConstructor
@Slf4j
public class StudentInvitationBatchConfig {

    private final StudentCourseInvitationService invitationService;
    private final CourseService courseService;
    private final JobBuilderFactory jobBuilderFactory;
    private final StepBuilderFactory stepBuilderFactory;

    @Bean
    @StepScope
    public ItemReader<String> invitationItemReader(
            @Value("#{jobParameters['emails']}") String emailsParam) {
        // Fix: Properly parse comma-separated emails
        List<String> emails = Arrays.asList(emailsParam.split(","));
        log.info("Processing {} emails: {}", emails.size(), emails);
        return new ListItemReader<>(emails);
    }

    @Bean
    @StepScope
    public ItemProcessor<String, String> invitationItemProcessor(
            @Value("#{jobParameters['courseId']}") Long courseId) {
        return email -> {
            try {
                log.info("Processing invitation for email: {}", email);
                Course course = courseService.getCourse(courseId);
                invitationService.processSingleInvitation(email.trim(), courseId, course);
                log.info("Successfully processed invitation for: {}", email);
                return email; // Return the email as confirmation of processing
            } catch (Exception e) {
                log.error("Failed to process invitation for email: {}", email, e);
                throw new RuntimeException("Failed to process invitation for: " + email, e);
            }
        };
    }

    @Bean
    public ItemWriter<String> invitationItemWriter() {
        return items -> {
            // Simple writer that just logs successful processing
            items.forEach(email -> log.info("Successfully sent invitation to: {}", email));
        };
    }

    @Bean
    public Step processInvitationStep() {
        return stepBuilderFactory.get("processInvitationStep")
                .<String, String>chunk(10) // Process 10 emails at a time
                .reader(invitationItemReader(null))
                .processor(invitationItemProcessor(null))
                .writer(invitationItemWriter())
                .faultTolerant()
                .skipLimit(100) // Skip up to 100 failed emails
                .skip(RuntimeException.class)
                .retryLimit(3) // Retry failed emails up to 3 times
                .retry(RuntimeException.class)
                .build();
    }

    @Bean
    public Job studentInvitationJob() {
        return jobBuilderFactory.get("studentInvitationJob")
                .start(processInvitationStep())
                .build();
    }
}
