package com.example.expensecatch.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.expensecatch.service.NotificationService;
import com.example.expensecatch.service.ExpenseService;
import com.example.expensecatch.entity.DeviceToken;
import com.example.expensecatch.repository.DeviceTokenRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api")
public class NotificationController {

    @Autowired
    private DeviceTokenRepository tokenRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ExpenseService expenseService;

    // 안드로이드에서 POST로 토큰 전송
    @PostMapping("/register-token")
    public Map<String, Object> registerToken(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String userId = request.get("userId");
            String token = request.get("token");
            String deviceType = request.getOrDefault("deviceType", "android");

            // 이미 등록된 토큰인지 확인
            var existing = tokenRepository.findByUserIdAndToken(userId, token);

            if (existing.isPresent()) {
                response.put("success", true);
                response.put("message", "이미 등록된 토큰입니다");
                response.put("tokenId", existing.get().getId());
            } else {
                // 새로 등록
                DeviceToken deviceToken = new DeviceToken(userId, token, deviceType);
                tokenRepository.save(deviceToken);

                response.put("success", true);
                response.put("message", "토큰 등록 성공");
                response.put("tokenId", deviceToken.getId());
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "토큰 등록 실패: " + e.getMessage());
        }

        return response;
    }

    //간단히 테스트
    @GetMapping("/test-notification")
    public Map<String, Object> testNotification(@RequestParam String userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<DeviceToken> tokens = tokenRepository.findByUserId(userId);

            if (tokens.isEmpty()) {
                response.put("success", false);
                response.put("message", "등록된 토큰이 없습니다");
                return response;
            }

            // 첫 번째 토큰으로 테스트
            String token = tokens.get(0).getToken();
            notificationService.sendNotification(token, "테스트 알림", "푸시 알림이 정상 작동합니다! 🎉");

            response.put("success", true);
            response.put("message", "테스트 알림 전송 완료");
            response.put("tokenCount", tokens.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "알림 전송 실패: " + e.getMessage());
        }

        return response;
    }

    //월의 지출이 설정을 넘으면 알림
    @PostMapping("/check-expense-alert")
    public Map<String, Object> checkExpenseAlert(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String userId = (String) request.get("userId");
            int year = (Integer) request.getOrDefault("year", 2025);
            int month = (Integer) request.getOrDefault("month", 8);
            int threshold = (Integer) request.getOrDefault("threshold", 100000); // 기본 10만원

            // 사용자 토큰 가져오기
            List<DeviceToken> tokens = tokenRepository.findByUserId(userId);

            if (tokens.isEmpty()) {
                response.put("success", false);
                response.put("message", "등록된 토큰이 없습니다");
                return response;
            }

            // 지출 체크
            List<String> alerts = expenseService.checkAndSendAlerts(
                    userId,
                    tokens.get(0).getToken(),
                    year,
                    month,
                    threshold
            );

            // 알림 전송
            for (String alertMsg : alerts) {
                for (DeviceToken dt : tokens) {
                    notificationService.sendNotification(dt.getToken(), "지출 알림", alertMsg);
                }
            }

            response.put("success", true);
            response.put("alertsSent", alerts.size());
            response.put("alerts", alerts);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "알림 체크 실패: " + e.getMessage());
        }

        return response;
    }
}