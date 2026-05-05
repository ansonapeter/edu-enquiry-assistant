package com.quanhack.edu_enquiry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private GroqService groqService;

    @Autowired
    private LeadRepository leadRepository;

    @PostMapping("/enquiry")
    public ResponseEntity<Map<String, String>> enquiry(@RequestBody ChatRequest request) {

        // Get AI response
        String aiResponse = groqService.askGroq(request.getQuestion());

        // Save lead to database
        Lead lead = new Lead();
        lead.setName(request.getName());
        lead.setEmail(request.getEmail());
        lead.setQuestion(request.getQuestion());
        lead.setAiResponse(aiResponse);
        leadRepository.save(lead);

        return ResponseEntity.ok(Map.of(
                "response", aiResponse,
                "status", "success"
        ));
    }

    @GetMapping("/leads")
    public ResponseEntity<?> getAllLeads() {
        return ResponseEntity.ok(leadRepository.findAll());
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("EduEnquiry Assistant is running!");
    }
}