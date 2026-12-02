package com.biolab.backend;

import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        if (args.length == 0) {
            BioLabFrontend.launch();
            return;
        }
        if (args.length == 1 && "--console".equals(args[0])) {
            runConsole();
            return;
        }
        throw new IllegalArgumentException("Usage: Main [--console]");
    }

    private static void runConsole() {
        System.out.println("=== BioLab: Inheritance and Gene Expression ===");
        System.out.println("Explore two genetics ideas:");
        System.out.println("- Inheritance: how alleles may be passed from parents to offspring.");
        System.out.println("- Gene expression: how an RNA sequence is translated into amino acids.");
        System.out.println("These are related topics in genetics, but the tools demonstrate them separately.");

        try {
            while (true) {
                printMenu();
                int choice = readInt("Choose an option:");

                switch (choice) {
                    case 1:
                        runProteinTranslator();
                        break;
                    case 2:
                        runPunnettSquareCalculator();
                        break;
                    case 3:
                        printHelp();
                        break;
                    case 4:
                        runAdditionalModels();
                        break;
                    case 5:
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Please choose a number from 1 to 5.");
                }

                System.out.println();
            }
        } catch (InputEndedException e) {
            System.out.println("\nInput ended. Goodbye!");
        }
    }

    private static void printMenu() {
        System.out.println("[Main Menu]");
        System.out.println("Featured genetics topics:");
        System.out.println("1. Gene expression - translate RNA into amino acids");
        System.out.println("2. Inheritance - predict offspring allele combinations");
        System.out.println("3. Help and examples");
        System.out.println("Additional biology models:");
        System.out.println("4. Population and epidemic models");
        System.out.println("5. Exit");
    }

    private static void printHelp() {
        System.out.println("[Help and Examples]");
        System.out.println("RNA translation:");
        System.out.println("  Enter RNA bases A, C, G, U in groups of three. Spaces are optional.");
        System.out.println("  Example: AUG UUU UAA -> Met Phe Stop");
        System.out.println("  Translation stops at the first stop codon; a start codon is not required.");
        System.out.println("Punnett square:");
        System.out.println("  Enter one allele per prompt. Use the same letter for one gene,");
        System.out.println("  uppercase for dominant and lowercase for recessive.");
        System.out.println("  Example: A, a, A, a -> AA, Aa, Aa, aa");
        System.out.println("  Phenotype percentages assume complete dominance.");
        System.out.println("Select either featured tool from the main menu to begin.");
    }

    private static void runAdditionalModels() {
        while (true) {
            System.out.println("[Additional Models]");
            System.out.println("1. Population Growth Simulator");
            System.out.println("2. Epidemic SIR Model");
            System.out.println("3. Back to main menu");
            int choice = readInt("Choose an option:");

            switch (choice) {
                case 1:
                    runPopulationSimulator();
                    break;
                case 2:
                    runEpidemicSirModel();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Please choose a number from 1 to 3.");
            }
        }
    }

    private static void runProteinTranslator() {
        while (true) {
            System.out.println("[Gene Expression: RNA Translation]");
            System.out.println("RNA is read in three-base codons, and each codon specifies an amino acid.");
            System.out.println("Example: AUG UUU UAA -> Met Phe Stop");

            try {
                String rna = readLine("RNA sequence (A, C, G, U):").trim();
                String protein = new ProteinTranslator().translateRna(rna);
                System.out.println("Translated amino acids: " + protein);
                if (protein.endsWith("Stop")) {
                    System.out.println("Translation ended at a stop codon.");
                } else {
                    System.out.println("No stop codon was present in the supplied sequence.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }

            if (!askToRepeat()) {
                return;
            }
        }
    }

    private static void runPopulationSimulator() {
        try {
            double initialPopulation = readDouble("Initial population:");
            double carryingCapacity = readDouble("Carrying capacity:");
            double growthRate = readDouble("Growth rate:");
            int timeSteps = readInt("Time steps:");

            PopulationSimulator simulator = new PopulationSimulator();
            double[] timeline = simulator.simulateLogisticGrowth(
                    initialPopulation, carryingCapacity, growthRate, timeSteps);

            System.out.println("Population after " + timeSteps + " time steps: "
                    + Math.round(timeline[timeSteps]));
        } catch (IllegalArgumentException | ArithmeticException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void runPunnettSquareCalculator() {
        while (true) {
            System.out.println("[Inheritance: Monohybrid Punnett Square]");
            System.out.println("A Punnett square combines one allele from each parent to show possible offspring genotypes.");
            System.out.println("Use uppercase for the dominant allele and lowercase for the recessive allele.");
            System.out.println("Example: Parent 1 = Aa, Parent 2 = Aa");

            try {
                char p1Allele1 = readAllele("Parent 1, allele 1:");
                char p1Allele2 = readAllele("Parent 1, allele 2:");
                char p2Allele1 = readAllele("Parent 2, allele 1:");
                char p2Allele2 = readAllele("Parent 2, allele 2:");

                PunnettSquareCalculator calculator = new PunnettSquareCalculator();
                String[][] square = calculator.calculatePunnettSquare(
                        p1Allele1, p1Allele2, p2Allele1, p2Allele2);
                Map<String, Integer> results =
                        calculator.calculateMonohybrid(p1Allele1, p1Allele2, p2Allele1, p2Allele2);

                System.out.println("Punnett square (Parent 1 gametes across; Parent 2 gametes down):");
                System.out.println("      " + p1Allele1 + "     " + p1Allele2);
                System.out.println("   +-----+-----+");
                System.out.println(p2Allele1 + "  | " + square[0][0] + "  | " + square[0][1] + "  |");
                System.out.println("   +-----+-----+");
                System.out.println(p2Allele2 + "  | " + square[1][0] + "  | " + square[1][1] + "  |");
                System.out.println("   +-----+-----+");
                System.out.println("Genotype counts (out of 4): " + results);

                int dominantPhenotypes = 0;
                for (Map.Entry<String, Integer> result : results.entrySet()) {
                    if (Character.isUpperCase(result.getKey().charAt(0))) {
                        dominantPhenotypes += result.getValue();
                    }
                }
                System.out.printf("Predicted phenotype: %d%% dominant, %d%% recessive.%n",
                        dominantPhenotypes * 25, (4 - dominantPhenotypes) * 25);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }

            if (!askToRepeat()) {
                return;
            }
        }
    }

    private static void runEpidemicSirModel() {
        try {
            double susceptible = readDouble("Initial susceptible:");
            double infectious = readDouble("Initial infectious:");
            double recovered = readDouble("Initial recovered:");
            double beta = readDouble("Infection rate (beta):");
            double gamma = readDouble("Recovery rate (gamma):");
            int days = readInt("Number of days:");
            double vaccinationCoverage = readDouble("Vaccination coverage (0 to 1):");

            EpidemicSirModel model = new EpidemicSirModel();
            double[][] results = model.simulateSirWithVaccination(
                    susceptible, infectious, recovered, beta, gamma, days,
                    vaccinationCoverage);

            System.out.println("Day " + days + " - Susceptible: "
                    + Math.round(results[0][days])
                    + " | Infectious: " + Math.round(results[1][days])
                    + " | Recovered: " + Math.round(results[2][days]));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt).trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            String input = readLine(prompt).trim();
            try {
                double value = Double.parseDouble(input);
                if (!Double.isFinite(value)) {
                    throw new NumberFormatException();
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static char readAllele(String prompt) {
        while (true) {
            String input = readLine(prompt).trim();
            if (input.length() == 1) {
                char allele = input.charAt(0);
                if ((allele >= 'A' && allele <= 'Z') || (allele >= 'a' && allele <= 'z')) {
                    return allele;
                }
            }
            System.out.println("Please enter one ASCII letter from A to Z.");
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt + " ");
        if (!scanner.hasNextLine()) {
            throw new InputEndedException();
        }
        return scanner.nextLine();
    }

    private static boolean askToRepeat() {
        while (true) {
            String answer = readLine("Run this tool again? (y/n):").trim();
            if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n") || answer.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    private static class InputEndedException extends RuntimeException {
    }
}
