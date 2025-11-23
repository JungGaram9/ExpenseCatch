package com.example.expensecatch.service;

import com.google.firebase.messaging.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;

@Service
public class NotificationService {

    /**
     * 단일기기 알림
     * @param deviceToken FCM 디바이스 토큰
     * @param title 알림 제목
     * @param body 알림 내용
     */
    public void sendNotification(String deviceToken, String title, String body) {
        try {
            // Message: FCM 메시지 객체
            Message message = Message.builder()
                    // setToken: 수신할 기기의 토큰
                    .setToken(deviceToken)
                    // setNotification: 알림 내용
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    // putData: 추가 데이터 (선택사항)
                    .putData("type", "expense_alert")
                    .build();

            // FirebaseMessaging.getInstance().send(): 메시지 전송
            String response = FirebaseMessaging.getInstance().send(message);
            System.out.println("푸시 알림 전송 성공: " + response);

        } catch (FirebaseMessagingException e) {
            System.err.println("푸시 알림 전송 실패: " + e.getMessage());
        }
    }

    /**
     * 기기에 알림
     * @param deviceTokens FCM 디바이스 토큰 리스트
     * @param title 알림 제목
     * @param body 알림 내용
     */
    public void sendMulticastNotification(List<String> deviceTokens, String title, String body) {
        try {
            // MulticastMessage: 여러 기기에 동시 전송
            MulticastMessage message = MulticastMessage.builder()
                    // addAllTokens: 모든 토큰 추가
                    .addAllTokens(deviceTokens)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .build();

            // sendMulticast: 여러 기기에 전송
            BatchResponse response = FirebaseMessaging.getInstance().sendMulticast(message);
            System.out.println("멀티캐스트 전송 성공: " + response.getSuccessCount() + "개");

        } catch (FirebaseMessagingException e) {
            System.err.println("멀티캐스트 전송 실패: " + e.getMessage());
        }
    }

    /**
     * 지출 초과 알림
     * @param deviceToken 디바이스 토큰
     * @param category 카테고리명
     * @param amount 지출 금액
     */
    public void sendExpenseAlert(String deviceToken, String category, int amount) {
        String title = "지출 개치";
        String body = String.format("%s 에 %,d원 사용했어요!", category, amount);
        sendNotification(deviceToken, title, body);
    }
}