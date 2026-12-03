package com.example.security_demo.entities.enums;

public enum StudentSubmissionStatus {
    PENDING,       // Henüz gönderilmedi
    SUBMITTED,     // Gönderildi
    LATE,          // Süresinden sonra gönderildi
    NOT_SUBMITTED  // Süresi geçti, gönderilmedi
}
