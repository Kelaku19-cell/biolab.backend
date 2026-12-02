package com.biolab.backend;

import java.util.LinkedHashMap;
import java.util.Map;

public class PunnettSquareCalculator {

    public Map<String, Integer> calculateMonohybrid(char p1Allele1, char p1Allele2, char p2Allele1, char p2Allele2) {
        String[][] square = calculatePunnettSquare(p1Allele1, p1Allele2, p2Allele1, p2Allele2);

        Map<String, Integer> genotypeCounts = new LinkedHashMap<>();
        for (String[] row : square) {
            for (String genotype : row) {
                genotypeCounts.put(genotype, genotypeCounts.getOrDefault(genotype, 0) + 1);
            }
        }

        return genotypeCounts;
    }

    public String[][] calculatePunnettSquare(
            char p1Allele1, char p1Allele2, char p2Allele1, char p2Allele2) {
        validateAllele(p1Allele1);
        validateAllele(p1Allele2);
        validateAllele(p2Allele1);
        validateAllele(p2Allele2);
        validateSameGene(p1Allele1, p1Allele2);
        validateSameGene(p1Allele1, p2Allele1);
        validateSameGene(p1Allele1, p2Allele2);

        char[] parent1 = {p1Allele1, p1Allele2};
        char[] parent2 = {p2Allele1, p2Allele2};
        String[][] square = new String[2][2];

        for (int row = 0; row < parent2.length; row++) {
            for (int column = 0; column < parent1.length; column++) {
                square[row][column] = formatGenotype(parent1[column], parent2[row]);
            }
        }

        return square;
    }

    private void validateAllele(char allele) {
        if (!((allele >= 'A' && allele <= 'Z') || (allele >= 'a' && allele <= 'z'))) {
            throw new IllegalArgumentException("Alleles must be alphabetic characters from A to Z.");
        }
    }

    private void validateSameGene(char first, char second) {
        if (Character.toLowerCase(first) != Character.toLowerCase(second)) {
            throw new IllegalArgumentException("All four alleles must represent the same gene.");
        }
    }

    private String formatGenotype(char c1, char c2) {
        // Standardize sorting so dominant alleles (capital letters) appear first
        if (Character.isLowerCase(c1) && Character.isUpperCase(c2)) {
            return "" + c2 + c1;
        }
        return "" + c1 + c2;
    }
}