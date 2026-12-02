# BioLab Genetics Toolkit

BioLab is a console-based biology project centered on two featured genetics ideas: inheritance and gene expression. They are related topics, but the app demonstrates them separately rather than presenting one as a step in the other.

1. **Gene expression: DNA-to-protein visual lesson** — accepts a 3′→5′ DNA template strand beginning with `TAC` (transcribed to the `AUG` start codon), animates complementary mRNA base pairing with a moving RNA polymerase marker, then shows a ribosome reading each codon and revealing its amino acid. Contextual hints explain the start codon, amino-acid codons, and stop codons. Learners can step through the process or play/pause the walkthrough.
2. **Inheritance: monohybrid Punnett square** — combines one allele from each parent and displays the four possible offspring combinations, genotype counts, and predicted dominant/recessive phenotype percentages, with an explanation of the genotype types and a reminder that probabilities are not guarantees.

The population growth simulator and epidemic SIR model are still available from **Additional biology models** in the main menu.

The main menu includes **Help and examples**. Each featured tool also shows an example, reports invalid input, and lets you run it again without returning to the main menu. Choose **Exit** (or end input) to close the application.

## Run the desktop app

Run `com.biolab.backend.Main` from the project directory to open the BioLab cover screen first. Select **Let's go** to continue to the Molecular Genetics Research Suite dashboard, which presents the RNA translation assembly line and Punnett square calculator side by side with direct navigation to each interactive workspace. Population growth and epidemic SIR remain available as additional models.
The window adapts to smaller sizes, scrolls when needed, supports keyboard navigation, and moves focus to the first input when a tool opens.
The infographic is stored locally at `assets\biolab-genetics-infographic.png`; it is loaded without network access or extra libraries.

To run from PowerShell in the project directory:

```powershell
javac -d out src\com\biolab\backend\*.java
java -cp out com.biolab.backend.Main
```

The previous console interface is still available with:

```powershell
java -cp out com.biolab.backend.Main --console
```

## Presentation examples

- **DNA-to-protein walkthrough:** enter template DNA `TAC AAA ATT` (3′→5′; `TAC` transcribes to the `AUG` start codon). The app builds mRNA `AUG UUU UAA`, then reveals `Met`, `Phe`, and `Stop` one codon at a time.
- **Inheritance:** enter `A`, `a`, `A`, `a` for the two parents to see a 1:2:1 genotype ratio and 75% dominant / 25% recessive phenotype prediction.

The Punnett square uses uppercase for a dominant allele and lowercase for its recessive form. It models one gene with complete dominance.
The console mode retains the original RNA-sequence translator; the desktop interface uses the step-by-step DNA template lesson.
