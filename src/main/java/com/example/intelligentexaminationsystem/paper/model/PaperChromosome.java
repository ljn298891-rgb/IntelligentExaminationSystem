package com.example.intelligentexaminationsystem.paper.model;

import java.util.List;

public record PaperChromosome(
        List<Long> questionIds,
        FitnessBreakdown fitness,
        int generation,
        boolean repaired
) {
}
