package com.example.expensecatch.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import jakarta.annotation.PostConstruct;
import java.io.IOException;

// @Configuration: 설정 클래스
@Configuration
public class FirebaseConfig {

    @PostConstruct
    public void initialize() {
        try {
            // 파일 읽기
            GoogleCredentials credentials = GoogleCredentials
                    .fromStream(new ClassPathResource("firebase-service-account.json")
                            .getInputStream());

            // 초기화
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .build();

            // Firebase 초기화 (이미 초기화되어 있으면 스킵)
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("✅ Firebase 초기화 완료!");
            }
        } catch (IOException e) {
            System.err.println("❌ Firebase 초기화 실패: " + e.getMessage());
        }
    }
}