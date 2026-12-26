package com.gitsdaq.contribution;

import java.time.LocalDate;

public record DailyContribution(LocalDate date, int count) {
}
