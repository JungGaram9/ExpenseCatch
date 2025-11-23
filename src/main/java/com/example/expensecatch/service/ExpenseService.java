package com.example.expensecatch.service;

import com.example.expensecatch.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.expensecatch.repository.PaymentRepository;
import com.example.expensecatch.entity.Payment;
import com.example.expensecatch.entity.User;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 메인 대시보드 데이터
     */
    public Map<String, Object> getDashboardData(String userId, int year, int month) {
        Map<String, Object> result = new HashMap<>();

        // 1. 현재 월 데이터
        Map<String, Object> currentMonth = getMonthlyExpenseData(userId, year, month);
        result.put("currentMonth", currentMonth);

        // 2. 이전 월 데이터
        int[] prevMonthYear = getPreviousMonth(year, month);
        Map<String, Object> previousMonth = getMonthlyExpenseData(
                userId, prevMonthYear[0], prevMonthYear[1]);
        result.put("previousMonth", previousMonth);

        // [수정 2] 그래프를 위해 현재 월 카테고리에 '지난달 금액' 정보 심어주기
        List<Map<String, Object>> currentCats = (List<Map<String, Object>>) currentMonth.get("categories");
        List<Map<String, Object>> prevCats = (List<Map<String, Object>>) previousMonth.get("categories");

        // 그래프 높이 계산을 위해 이번달/지난달 통틀어 가장 큰 금액 찾기 (최대 높이 기준점)
        int maxGraphAmount = 1; // 0으로 나누기 방지

        for (Map<String, Object> curCat : currentCats) {
            String catName = (String) curCat.get("name");
            int curAmount = (Integer) curCat.get("amount");

            // 지난달에서 같은 카테고리 찾기
            int prevAmount = 0;
            for(Map<String, Object> pCat : prevCats) {
                if(pCat.get("name").equals(catName)) {
                    prevAmount = (Integer) pCat.get("amount");
                    break;
                }
            }
            curCat.put("prevAmount", prevAmount); // 지난달 금액 추가

            // 최대값 갱신 (그래프 비율용)
            maxGraphAmount = Math.max(maxGraphAmount, Math.max(curAmount, prevAmount));
        }
        result.put("maxGraphAmount", maxGraphAmount);

        // 3. 월별 비교
        Map<String, Object> comparison = compareMonths(currentMonth, previousMonth);
        result.put("comparison", comparison);

        // 4. 고정지출
        List<Map<String, Object>> fixedExpenses = getFixedExpenses(userId, year, month);
        result.put("fixedExpenses", fixedExpenses);
        int fixedTotal = fixedExpenses.stream()
                .mapToInt(item -> (Integer) item.get("amount"))
                .sum();
        result.put("fixedTotal", fixedTotal);

        // 5. 나이별 평균 비교 (실제 계산)
        Map<String, Object> ageComparison = getAgeComparison(userId, year, month);
        result.put("ageComparison", ageComparison);

        // 6. 월 정보
        result.put("year", year);
        result.put("month", month);

        return result;
    }

    /**
     * 월별 지출 데이터
     */
    public Map<String, Object> getMonthlyExpenseData(String userId, int year, int month) {
        List<Payment> payments = paymentRepository.findMonthlyPayments(userId, year, month);
        Map<String, Object> result = new HashMap<>();
        result.put("year", year);
        result.put("month", month);

        // 총 지출
        int totalAmount = payments.stream()
                .mapToInt(Payment::getAmount)
                .sum();
        result.put("totalAmount", totalAmount);

        // 카테고리별 지출 (이름 기준)
        Map<String, Integer> categoryAmounts = payments.stream()
                .collect(Collectors.groupingBy(
                        p -> convertCodeToName(p.getMerchantCode()), // 코드가 아닌 '이름'으로 그룹핑
                        Collectors.summingInt(Payment::getAmount)
                ));

        List<Map<String, Object>> categories = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : categoryAmounts.entrySet()) {
            Map<String, Object> category = new HashMap<>();
            category.put("name", entry.getKey()); //이름이 키가 됨
            category.put("amount", entry.getValue());

            int percentage = totalAmount > 0 ?
                    (entry.getValue() * 100 / totalAmount) : 0;
            category.put("percentage", percentage);

            categories.add(category);
        }

        // '기타'는 무조건 맨 뒤로, 나머지는 금액 큰 순서대로
        categories.sort((c1, c2) -> {
            String name1 = (String) c1.get("name");
            String name2 = (String) c2.get("name");
            int amount1 = (Integer) c1.get("amount");
            int amount2 = (Integer) c2.get("amount");

            // 왼쪽이 '기타'면 뒤로 (return 1)
            if ("기타".equals(name1) && !"기타".equals(name2)) return 1;

            // 오른쪽이 '기타'면 왼쪽이 앞으로 (return -1)
            if (!"기타".equals(name1) && "기타".equals(name2)) return -1;

            // 둘 다 '기타'가 아니거나, 둘 다 '기타' -> 금액 높은 순 정렬
            return Integer.compare(amount2, amount1);
        });

        result.put("categories", categories);

        List<Map<String, Object>> items = payments.stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("merchantName", p.getMerchantName());
            item.put("amount", p.getAmount());
            item.put("date", p.getPaymentDate());
            item.put("category", convertCodeToName(p.getMerchantCode()));
            return item;
        }).collect(Collectors.toList());

        result.put("items", items);

        return result;
    }

    //카테고리 상세
    public List<Map<String, Object>> getCategoryDetails(String userId, int year, int month, String categoryName) {
        //모든 결제 내역
        List<Payment> payments = paymentRepository.findMonthlyPayments(userId, year, month);

        // 해당 카테고리만 필터링
        return payments.stream()
                .filter(p -> convertCodeToName(p.getMerchantCode()).equals(categoryName))
                .map(payment -> {
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("date", payment.getPaymentDate().toString());
                    detail.put("merchantName", payment.getMerchantName());
                    detail.put("amount", payment.getAmount());
                    detail.put("additionalInfo", ""); // 추가 정보 (선택사항)
                    return detail;
                })
                .collect(Collectors.toList());
    }

    //고정지출 찾기
    private List<Map<String, Object>> getFixedExpenses(String userId, int year, int month) {
        List<Payment> payments = paymentRepository.findMonthlyPayments(userId, year, month);

        List<String> fixedKeywords = Arrays.asList(
                "NETFLIX", "넷플릭스", "멜론", "유튜브", "프리미엄", "구독"
        );

        return payments.stream()
                .filter(p -> fixedKeywords.stream().anyMatch(k ->
                        p.getMerchantName().toUpperCase().contains(k.toUpperCase())))
                .map(p -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", p.getMerchantName());
                    item.put("amount", p.getAmount());
                    item.put("date", p.getPaymentDate().toString());
                    return item;
                })
                .collect(Collectors.toList());
    }

    //월별 비교
    private Map<String, Object> compareMonths(
            Map<String, Object> current,
            Map<String, Object> previous
    ) {
        Map<String, Object> comparison = new HashMap<>();

        int currentTotal = (Integer) current.get("totalAmount");
        int previousTotal = (Integer) previous.get("totalAmount");

        int difference = currentTotal - previousTotal;
        double changePercent = previousTotal > 0 ?
                ((double) difference / previousTotal * 100) : 0;

        comparison.put("difference", difference);
        comparison.put("changePercent", Math.round(changePercent * 10) / 10.0);
        comparison.put("increased", difference > 0);

        return comparison;
    }

    //나이별 평균 비교
    private Map<String, Object> getAgeComparison(String userId, int year, int month) {
        Map<String, Object> result = new HashMap<>();

        User currentUser = userRepository.findByUserId(userId);
        if (currentUser == null || currentUser.getAge() == null) {
            // 사용자 정보 없으면 기본값 반환
            result.put("available", false);
            return result;
        }

        int userAge = currentUser.getAge();

        // 사용자 지출
        Map<String, Object> userExpense = getMonthlyExpenseData(userId, year, month);
        int userTotal = (Integer) userExpense.get("totalAmount");

        // 나이대 계산
        int ageGroup = (userAge / 10) * 10;

        // 같은 나이대의 사용자 찾기
        List<User> allUsers = userRepository.findAll();
        List<String> sameAgeGroupUsers = allUsers.stream()
                .filter(u -> u.getAge() != null)
                .filter(u -> (u.getAge() / 10) * 10 == ageGroup)
                .filter(u -> !u.getUserId().equals(userId)) // 본인 제외
                .map(User::getUserId)
                .collect(Collectors.toList());

        // 같은 나이대 평균 계산
        if (sameAgeGroupUsers.isEmpty()) {
            result.put("available", false);
            return result;
        }

        List<Integer> ageGroupTotals = sameAgeGroupUsers.stream()
                .map(uid -> {
                    Map<String, Object> data = getMonthlyExpenseData(uid, year, month);
                    return (Integer) data.get("totalAmount");
                })
                .collect(Collectors.toList());

        int ageGroupAverage = (int) ageGroupTotals.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);

        result.put("available", true);
        result.put("userTotal", userTotal);
        result.put("ageGroup", ageGroup);
        result.put("ageGroupAverage", ageGroupAverage);
        result.put("difference", userTotal - ageGroupAverage);
        result.put("higherThanAverage", userTotal > ageGroupAverage);

        double percentDiff = ageGroupAverage > 0 ?
                ((double)(userTotal - ageGroupAverage) / ageGroupAverage * 100) : 0;
        result.put("percentDifference", Math.round(percentDiff * 10) / 10.0);

        return result;
    }

    //알림 체크 및 전송
    public List<String> checkAndSendAlerts(
            String userId,
            String deviceToken,
            int year,
            int month,
            int threshold
    ) {
        List<String> alerts = new ArrayList<>();

        Map<String, Object> data = getMonthlyExpenseData(userId, year, month);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> categories =
                (List<Map<String, Object>>) data.get("categories");

        for (Map<String, Object> cat : categories) {
            String name = (String) cat.get("name");
            int amount = (Integer) cat.get("amount");

            if (amount >= threshold) {
                String alertMsg = name + " 카테고리에서 " +
                        String.format("%,d", amount) + "원 사용했어요!";
                alerts.add(alertMsg);
            }
        }

        return alerts;
    }

    //이전 월 계산
    private int[] getPreviousMonth(int year, int month) {
        int prevMonth = month - 1;
        int prevYear = year;

        if (prevMonth == 0) {
            prevMonth = 12;
            prevYear--;
        }

        return new int[]{prevYear, prevMonth};
    }

    //다음 월 계산
    public int[] getNextMonth(int year, int month) {
        int nextMonth = month + 1;
        int nextYear = year;

        if (nextMonth == 13) {
            nextMonth = 1;
            nextYear++;
        }

        return new int[]{nextYear, nextMonth};
    }

    //업종코드 변환
    private String convertCodeToName(String code) {
        if (code == null) return "기타";

        return switch (code) {
            case "5411", "5412", "5499" -> "식비";  // 식료품점, 편의점
            case "5812", "5813", "5814" -> "식비";  // 레스토랑, 바, 카페
            case "5541", "5542", "4121" -> "교통";  // 주유소, 자동차, 택시
            case "5062", "5732", "5734" -> "잡화";  // 전자제품, 컴퓨터
            case "4722", "4511" -> "여행";          // 여행사, 항공
            case "5964", "5965" -> "잡화";          // 통신판매
            case "7832", "7841" -> "문화";          // 영화관, 비디오
            case "7999", "7941" -> "여가";          // 레저, 스포츠
            case "5912", "5122" -> "의료";          // 약국, 의약품
            case "5948", "5655", "5651" -> "잡화";  // 가방, 스포츠용품, 의류
            default -> "기타";
        };
    }
}

