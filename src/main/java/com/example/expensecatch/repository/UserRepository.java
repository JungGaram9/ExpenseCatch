package com.example.expensecatch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.expensecatch.entity.User;

//데이터 저장소
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    // userId로 사용자 찾기
    User findByUserId(String userId);
}
