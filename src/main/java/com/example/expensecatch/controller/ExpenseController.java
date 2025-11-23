package com.example.expensecatch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.expensecatch.service.ExpenseService;
import java.util.Map;
import java.util.List;

@Controller
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    /**
     * 홈 - /expenses로 리다이렉트
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/expenses";
    }

    /**
     * 메인 대시보드
     */
    @GetMapping("/expenses")
    public String showExpenses(
            @RequestParam(defaultValue = "2025") int year,
            @RequestParam(defaultValue = "8") int month,
            Model model
    ) {
        String userId = "U_1001";

        Map<String, Object> dashboardData =
                expenseService.getDashboardData(userId, year, month);

        model.addAttribute("dashboard", dashboardData);
        model.addAttribute("year", year);
        model.addAttribute("month", month);

        return "expense-dashboard";
    }

    /**
     * 카테고리 상세 페이지
     */
    @GetMapping("/category-detail")
    public String categoryDetail(
            @RequestParam String category,
            @RequestParam int year,
            @RequestParam int month,
            Model model
    ) {
        String userId = "U_1001";

        // 해당 카테고리의 상세 내역 조회
        List<Map<String, Object>> details =
                expenseService.getCategoryDetails(userId, year, month, category);

        // 총액 계산
        int totalAmount = details.stream()
                .mapToInt(item -> (Integer) item.get("amount"))
                .sum();

        model.addAttribute("category", category);
        model.addAttribute("details", details);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("itemCount", details.size());
        model.addAttribute("year", year);
        model.addAttribute("month", month);

        return "category-detail";
    }
}