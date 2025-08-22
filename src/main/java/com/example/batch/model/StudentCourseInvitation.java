package com.example.batch.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;

@Entity
@Table(name = "student_course_invitations")
@Data
public class StudentCourseInvitation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false)
    private Long courseId;
    
    @Column(nullable = false)
    private String invitationCode;
    
    @Column(nullable = false)
    private OffsetDateTime expiryDate;
    
    @Column(nullable = false)
    private Boolean isUsed = false;
    
    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
