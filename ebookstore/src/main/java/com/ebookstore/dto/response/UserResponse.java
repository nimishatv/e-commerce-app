package com.ebookstore.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Integer giftPoints;
    private LocalDateTime createdAt;
}

// Made with Bob
