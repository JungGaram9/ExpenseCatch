package com.example.expensecatch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.expensecatch.entity.Payment;
import java.util.List;

@Repository

public interface PaymentRepository extends JpaRepository<Payment, String> {

    @Query("SELECT p FROM Payment p WHERE p.userId = :userId AND p.excluded = false")
    List<Payment> findActivePaymentsByUser(@Param("userId") String userId);

    @Query("SELECT p FROM Payment p " +
            "WHERE p.userId = :userId " +
            "AND FUNCTION('YEAR', p.paymentDate) = :year " +
            "AND FUNCTION('MONTH', p.paymentDate) = :month " +
            "AND p.excluded = false " +
            "ORDER BY p.paymentDate DESC")
    List<Payment> findMonthlyPayments(
            @Param("userId") String userId,
            @Param("year") int year,
            @Param("month") int month
    );
}
