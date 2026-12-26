package com.gitsdaq.stock;

import java.time.LocalDate;

// price는 반올림하지 않은 값이다
public record DailyPrice(LocalDate date, int count, double changeRate, double price) {
}
