package com.gitsdaq.stock;

final class IdlePenalty {

    private static final int START_DAY = 3;
    private static final double RATE = 0.008;

    private IdlePenalty() {
    }

    // 기여 없는 날이 3일째가 되는 날부터 매일 추가로 내린다
    static double of(int idleDays) {
        return idleDays >= START_DAY ? RATE : 0;
    }
}
