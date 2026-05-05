package com.quanhack.edu_enquiry;

import lombok.Data;

@Data
public class ChatRequest {
    private String name;
    private String email;
    private String question;
}