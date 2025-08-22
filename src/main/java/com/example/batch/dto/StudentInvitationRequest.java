package com.example.batch.dto;

import lombok.Data;
import java.util.List;

@Data
public class StudentInvitationRequest {
    private Long courseId;
    private List<String> emails;
}
