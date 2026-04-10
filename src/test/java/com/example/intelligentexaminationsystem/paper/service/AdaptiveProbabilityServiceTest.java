package com.example.intelligentexaminationsystem.paper.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptiveProbabilityServiceTest {

    private final AdaptiveProbabilityService adaptiveProbabilityService = new AdaptiveProbabilityService();

    @Test
    void shouldReduceMutationForHighFitnessChromosome() {
        BigDecimal mutationRate = adaptiveProbabilityService.mutationRate(new BigDecimal("0.92"), new BigDecimal("0.60"));

        assertThat(mutationRate).isLessThan(new BigDecimal("0.10"));
    }

    @Test
    void shouldKeepLowFitnessChromosomeMoreExploratoryThanHighFitnessOne() {
        BigDecimal highFitnessCrossover = adaptiveProbabilityService.crossoverRate(new BigDecimal("0.92"), new BigDecimal("0.60"));
        BigDecimal lowFitnessCrossover = adaptiveProbabilityService.crossoverRate(new BigDecimal("0.30"), new BigDecimal("0.60"));
        BigDecimal highFitnessMutation = adaptiveProbabilityService.mutationRate(new BigDecimal("0.92"), new BigDecimal("0.60"));
        BigDecimal lowFitnessMutation = adaptiveProbabilityService.mutationRate(new BigDecimal("0.30"), new BigDecimal("0.60"));

        assertThat(lowFitnessCrossover).isGreaterThan(highFitnessCrossover);
        assertThat(lowFitnessMutation).isGreaterThan(highFitnessMutation);
    }
}
