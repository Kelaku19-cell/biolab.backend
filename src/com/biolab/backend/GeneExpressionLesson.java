package com.biolab.backend;

public final class GeneExpressionLesson {
    private static final int MAX_BASES = 90;
    private final String dnaTemplate;
    private final String messengerRna;

    public GeneExpressionLesson(String dnaTemplate) {
        if (dnaTemplate == null) {
            throw new IllegalArgumentException("DNA template cannot be null.");
        }

        String cleanSequence = dnaTemplate.toUpperCase().replaceAll("\\s+", "");
        if (cleanSequence.isEmpty()) {
            throw new IllegalArgumentException("DNA template cannot be empty.");
        }
        if (cleanSequence.length() > MAX_BASES) {
            throw new IllegalArgumentException("For this visual lesson, enter no more than 90 DNA bases.");
        }
        for (int i = 0; i < cleanSequence.length(); i++) {
            char base = cleanSequence.charAt(i);
            if (base != 'A' && base != 'C' && base != 'G' && base != 'T') {
                throw new IllegalArgumentException(
                        "Invalid DNA base '" + base + "' at position " + (i + 1) + ". Use A, C, G, or T.");
            }
        }
        if (cleanSequence.length() % 3 != 0) {
            throw new IllegalArgumentException("DNA template length must be a multiple of 3 bases.");
        }
        if (!cleanSequence.startsWith("TAC")) {
            throw new IllegalArgumentException(
                    "For this lesson, begin the 3′→5′ DNA template with TAC so the mRNA starts with the AUG start codon.");
        }

        StringBuilder rna = new StringBuilder(cleanSequence.length());
        for (int i = 0; i < cleanSequence.length(); i++) {
            rna.append(transcribeBase(cleanSequence.charAt(i)));
        }
        this.dnaTemplate = cleanSequence;
        this.messengerRna = rna.toString();
    }

    public String getDnaTemplate() {
        return dnaTemplate;
    }

    public String getMessengerRna() {
        return messengerRna;
    }

    public int getCodonCount() {
        return messengerRna.length() / 3;
    }

    public String getCodon(int index) {
        checkCodonIndex(index);
        return messengerRna.substring(index * 3, index * 3 + 3);
    }

    public String translateCodon(int index) {
        return new ProteinTranslator().translateRna(getCodon(index));
    }

    private void checkCodonIndex(int index) {
        if (index < 0 || index >= getCodonCount()) {
            throw new IndexOutOfBoundsException("Codon index is outside the DNA template.");
        }
    }

    private char transcribeBase(char dnaBase) {
        switch (dnaBase) {
            case 'A':
                return 'U';
            case 'T':
                return 'A';
            case 'C':
                return 'G';
            case 'G':
                return 'C';
            default:
                throw new IllegalArgumentException("Unsupported DNA base: " + dnaBase);
        }
    }
}
