package com.example.expensecatch.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Users")
public class User {

    @Id
    @Column(name = "user_id")
    private String userId;

    @Column(name = "age")
    private Integer userAge;

    public User() {
    }

    // Getter & Setter
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Integer getAge() {
        return userAge;
    }

    public void setAge(Integer age) {
        this.userAge = age;
    }
}
