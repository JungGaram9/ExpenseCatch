package com.example.expensecatch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.expensecatch.entity.DeviceToken;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Long> {

    // 사용자 ID로 모든 토큰 찾기
    List<DeviceToken> findByUserId(String userId);

    // 특정 토큰 찾기
    Optional<DeviceToken> findByToken(String token);

    // 사용자 ID와 토큰으로 찾기
    Optional<DeviceToken> findByUserIdAndToken(String userId, String token);
}