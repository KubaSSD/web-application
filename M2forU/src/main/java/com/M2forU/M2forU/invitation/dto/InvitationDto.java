package com.M2forU.M2forU.invitation.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class InvitationDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private LocalDateTime sentAt;
}