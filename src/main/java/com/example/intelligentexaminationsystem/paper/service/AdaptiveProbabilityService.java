package com.example.intelligentexaminationsystem.paper.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class AdaptiveProbabilityService {

    private static final BigDecimal BASE_CROSSOVER_RATE = new BigDecimal("0.75");
    private static final BigDecimal BASE_MUTATION_RATE = new BigDecimal("0.05");
    private static final BigDecimal CROSSOVER_ADJUSTMENT = new BigDecimal("0.20");
    private static final BigDecimal MUTATION_ADJUSTMENT = new BigDecimal("0.10");
    private static final BigDecimal MIN_CROSSOVER_RATE = new BigDecimal("0.55");
    private static final BigDecimal MAX_CROSSOVER_RATE = new BigDecimal("0.90");
    private static final BigDecimal MIN_MUTATION_RATE = new BigDecimal("0.01");
    private static final BigDecimal MAX_MUTATION_RATE = new BigDecimal("0.20");

    public BigDecimal crossoverRate(BigDecimal chromosomeFitness, BigDecimal populationAverage) {
        BigDecimal rate = BASE_CROSSOVER_RATE.add(populationAverage.subtract(chromosomeFitness).multiply(CROSSOVER_ADJUSTMENT));
        return clamp(rate, MIN_CROSSOVER_RATE, MAX_CROSSOVER_RATE);
    }

    public BigDecimal mutationRate(BigDecimal chromosomeFitness, BigDecimal populationAverage) {
        BigDecimal rate = BASE_MUTATION_RATE.add(populationAverage.subtract(chromosomeFitness).multiply(MUTATION_ADJUSTMENT));
        return clamp(rate, MIN_MUTATION_RATE, MAX_MUTATION_RATE);
    }

    private BigDecimal clamp(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (value.compareTo(min) < 0) {
            return min.setScale(4, RoundingMode.HALF_UP);
        }
        if (value.compareTo(max) > 0) {
            return max.setScale(4, RoundingMode.HALF_UP);
        }
        return value.setScale(4, RoundingMode.HALF_UP);
    }
}
