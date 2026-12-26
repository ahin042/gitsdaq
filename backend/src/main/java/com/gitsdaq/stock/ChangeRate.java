package com.gitsdaq.stock;

final class ChangeRate {

    private static final double UNIT = 0.03;

    private ChangeRate() {
    }

    // 평소보다 얼마나 더 기여했는지를 하루 -3% ~ +4.5% 변동률로 바꾼다
    static double of(int count, double average) {
        return Math.clamp((count - average) / (average + 1), -1.0, 1.5) * UNIT;
    }
}
