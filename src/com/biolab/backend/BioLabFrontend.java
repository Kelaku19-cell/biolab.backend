package com.biolab.backend;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class BioLabFrontend extends JFrame {
    private static final Color BACKGROUND = new Color(245, 250, 247);
    private static final Color GREEN = new Color(24, 105, 75);
    private static final Color CTA_BLUE = new Color(0, 105, 89);
    private static final Color CTA_BLUE_BORDER = new Color(0, 77, 65);
    private static final Color TEXT = new Color(34, 52, 44);
    private static final Color MUTED = new Color(82, 101, 91);
    private static final Color SECONDARY_BUTTON = new Color(224, 225, 241, 44);
    private static final Color SECONDARY_BORDER = new Color(196, 151, 174);
    private final JPanel content = new JPanel(new BorderLayout());

    public BioLabFrontend() {
        super("BioLab | Molecular Genetics Research Suite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 500));
        setSize(1100, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        content.setBackground(BACKGROUND);
        setContentPane(content);
        showWelcome();
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Could not apply system theme: " + e.getMessage());
            }
            new BioLabFrontend().setVisible(true);
        });
    }

    public static void main(String[] args) {
        launch();
    }

    private void showWelcome() {
        content.removeAll();
        JPanel page = page();
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(label("BIOLAB  /  GENETICS LEARNING", 12, GREEN));
        JLabel welcome = label("Welcome to BioLab", 30, TEXT);
        welcome.setBorder(BorderFactory.createEmptyBorder(8, 0, 5, 0));
        header.add(welcome);
        header.add(label("See how genetic information connects to proteins and inherited traits.", 14, MUTED));
        page.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        InfographicPanel infographic = new InfographicPanel();
        center.add(infographic, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        JLabel caption = label(
                "Start with the visual guide, then explore RNA translation and the Punnett square.",
                13, MUTED);
        footer.add(caption, BorderLayout.CENTER);
        JButton letsGo = primaryButton("Let's go  →");
        letsGo.setBackground(CTA_BLUE);
        letsGo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CTA_BLUE_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 17, 10, 17)));
        letsGo.setMnemonic('G');
        letsGo.getAccessibleContext().setAccessibleDescription("Open the BioLab main dashboard.");
        letsGo.addActionListener(event -> showHome());
        footer.add(letsGo, BorderLayout.EAST);
        page.add(footer, BorderLayout.SOUTH);
        content.add(scrollPage(page), BorderLayout.CENTER);
        getRootPane().setDefaultButton(letsGo);
        content.revalidate();
        content.repaint();
    }

    private void showHome() {
        content.removeAll();
        getRootPane().setDefaultButton(null);
        JPanel page = page();
        page.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        JPanel topBar = new JPanel(new BorderLayout(18, 0));
        topBar.setBackground(new Color(0, 83, 72));
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel brand = label("BioLab  |  Molecular Genetics Research Suite", 19, Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 19));
        topBar.add(brand, BorderLayout.WEST);
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navigation.setOpaque(false);
        JButton rnaNavigation = headerButton("RNA Assembly Line");
        rnaNavigation.addActionListener(event -> showRnaTool());
        JButton punnettNavigation = headerButton("Punnett Calculator");
        punnettNavigation.addActionListener(event -> showPunnettTool());
        navigation.add(rnaNavigation);
        navigation.add(punnettNavigation);
        topBar.add(navigation, BorderLayout.EAST);
        page.add(topBar, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 20, 0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(24, 0, 16, 0));
        cards.add(featureCard("01", "Live RNA Translation Assembly Line", "Gene expression",
                "Follow DNA transcription into mRNA, then reveal codons and amino acids step by step.",
                "Example DNA template: TAC AAA ATT", this::showRnaTool));
        cards.add(featureCard("02", "Live Punnett Square Calculator", "Inheritance",
                "Enter parent genotypes to build a Punnett square and explore predicted offspring outcomes.",
                "Example cross: Aa × Aa", this::showPunnettTool));
        cards.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                boolean stackCards = cards.getWidth() < 680;
                GridLayout layout = (GridLayout) cards.getLayout();
                if (stackCards != (layout.getRows() == 2)) {
                    cards.setLayout(stackCards
                            ? new GridLayout(2, 1, 0, 16)
                            : new GridLayout(1, 2, 20, 0));
                    cards.revalidate();
                }
            }
        });

        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.add(cards, BorderLayout.CENTER);

        JPanel additional = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        additional.setOpaque(false);
        additional.add(label("Additional models:", 12, MUTED));
        JButton population = secondaryButton("Population growth");
        population.setMnemonic('P');
        population.addActionListener(event -> runPopulationModel());
        JButton sir = secondaryButton("Epidemic SIR");
        sir.setMnemonic('S');
        sir.addActionListener(event -> runSirModel());
        additional.add(population);
        additional.add(sir);
        middle.add(additional, BorderLayout.SOUTH);

        JButton help = secondaryButton("How to use BioLab");
        help.setMnemonic('H');
        help.addActionListener(event -> showHelp());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.setOpaque(false);
        footer.add(help);

        page.add(middle, BorderLayout.CENTER);
        JLabel note = label("Explore gene expression and inheritance side by side; open either tool for its interactive workspace.", 13, MUTED);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(footer, BorderLayout.NORTH);
        bottom.add(note, BorderLayout.SOUTH);
        page.add(bottom, BorderLayout.SOUTH);
        content.add(scrollPage(page), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JButton headerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 105, 89));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(112, 184, 164)),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        return button;
    }

    private JPanel featureCard(String number, String title, String category, String description, String example, Runnable action) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 232, 228)),
                BorderFactory.createEmptyBorder(18, 20, 20, 20)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel numberLabel = label(number, 13, GREEN);
        numberLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel categoryLabel = label(category.toUpperCase(), 11, MUTED);
        categoryLabel.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        categoryLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel titleLabel = label(title, 20, TEXT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel descriptionLabel = label("<html><div style='width:250px'>" + description + "</div></html>", 14, MUTED);
        descriptionLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel exampleLabel = label(example, 13, GREEN);
        exampleLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 14, 0));
        exampleLabel.setAlignmentX(LEFT_ALIGNMENT);
        IllustrationPanel illustration = new IllustrationPanel(category.equals("Gene expression"));
        illustration.setAlignmentX(LEFT_ALIGNMENT);
        JButton open = primaryButton(category.equals("Gene expression") ? "Start assembly line" : "Open calculator");
        open.setBackground(CTA_BLUE);
        open.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CTA_BLUE_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 17, 10, 17)));
        open.getAccessibleContext().setAccessibleName("Open " + title);
        open.addActionListener(event -> action.run());

        card.add(numberLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(illustration);
        card.add(categoryLabel);
        card.add(titleLabel);
        card.add(descriptionLabel);
        card.add(exampleLabel);
        card.add(open);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private void showRnaTool() {
        content.removeAll();
        JPanel page = page();
        page.add(toolHeading("DNA to Protein", "Gene expression",
                "Follow transcription and translation one step at a time."), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel instruction = label(
                "Enter the DNA template 3′ → 5′, starting with TAC (the mRNA start codon is AUG).",
                14, TEXT);
        instruction.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));
        instruction.setAlignmentX(LEFT_ALIGNMENT);
        JTextField dnaInput = new JTextField("TAC AAA ATT");
        styleInput(dnaInput);
        dnaInput.getAccessibleContext().setAccessibleDescription(
                "Enter the DNA template strand from 3 prime to 5 prime using A, C, G, and T.");
        dnaInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        dnaInput.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sequenceHelp = label(
                "Example: TAC AAA ATT. Use A, C, G, T; spaces optional; complete codons, up to 90 bases.",
                12, MUTED);
        sequenceHelp.setBorder(BorderFactory.createEmptyBorder(7, 0, 12, 0));
        sequenceHelp.setAlignmentX(LEFT_ALIGNMENT);

        JButton start = primaryButton("Start visual walkthrough");
        start.setMnemonic('S');
        start.setAlignmentX(LEFT_ALIGNMENT);

        JLabel progress = label(
                "Step 1: DNA stores the instructions. Start to reveal complementary mRNA base pairs.",
                14, GREEN);
        progress.setBorder(BorderFactory.createEmptyBorder(16, 0, 12, 0));
        progress.setAlignmentX(LEFT_ALIGNMENT);

        DNAProgressPanel diagram = new DNAProgressPanel();
        JScrollPane diagramScroll = new JScrollPane(diagram);
        diagramScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 232, 228)));
        diagramScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        diagramScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        diagramScroll.getViewport().setBackground(Color.WHITE);
        diagramScroll.setPreferredSize(new Dimension(840, 178));
        diagramScroll.setAlignmentX(LEFT_ALIGNMENT);

        JLabel aminoAcids = label("Amino acids will appear here after translation begins.", 17, TEXT);
        aminoAcids.setBorder(BorderFactory.createEmptyBorder(14, 0, 5, 0));
        aminoAcids.setAlignmentX(LEFT_ALIGNMENT);
        JLabel explanation = label("", 13, MUTED);
        explanation.setAlignmentX(LEFT_ALIGNMENT);
        setWrappedHint(explanation, "Each codon is a group of three mRNA bases. Start the walkthrough to see what each one does.");
        JPanel hintPanel = new JPanel(new BorderLayout(0, 6));
        hintPanel.setBackground(new Color(239, 247, 242));
        hintPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(211, 229, 218)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        hintPanel.add(label("LEARNING HINT", 11, GREEN), BorderLayout.NORTH);
        hintPanel.add(explanation, BorderLayout.CENTER);
        hintPanel.setAlignmentX(LEFT_ALIGNMENT);

        JButton next = primaryButton("Transcribe next codon");
        next.setEnabled(false);
        JButton play = secondaryButton("Play walkthrough");
        play.setMnemonic('P');
        play.setEnabled(false);
        JButton reset = secondaryButton("Start over");
        reset.setEnabled(false);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.setOpaque(false);
        controls.setAlignmentX(LEFT_ALIGNMENT);
        controls.add(start);
        controls.add(next);
        controls.add(play);
        controls.add(reset);

        final GeneExpressionLesson[] lesson = {null};
        final int[] transcribedBases = {0};
        final int[] translatedCodons = {0};
        final boolean[] translating = {false};
        final boolean[] stopped = {false};
        final Timer[] activeAnimation = {null};
        final Timer[] playbackTimer = {null};
        StringBuilder translatedProtein = new StringBuilder();

        start.addActionListener(event -> {
            try {
                lesson[0] = new GeneExpressionLesson(dnaInput.getText());
                transcribedBases[0] = 0;
                translatedCodons[0] = 0;
                translating[0] = false;
                stopped[0] = false;
                translatedProtein.setLength(0);
                activeAnimation[0] = null;
                diagram.setLesson(lesson[0]);
                aminoAcids.setText("Amino acids will appear here after translation begins.");
                setWrappedHint(explanation, "DNA template is read 3′ → 5′; complementary mRNA is built 5′ → 3′.");
                progress.setText("DNA loaded. Press “Transcribe next codon” to pair the first three bases.");
                dnaInput.setEnabled(false);
                start.setEnabled(false);
                next.setEnabled(true);
                play.setEnabled(true);
                reset.setEnabled(true);
                getRootPane().setDefaultButton(next);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Check the DNA template", JOptionPane.WARNING_MESSAGE);
            }
        });

        next.addActionListener(event -> {
            GeneExpressionLesson current = lesson[0];
            if (current == null || stopped[0]) {
                return;
            }

            if (!translating[0]) {
                if (transcribedBases[0] < current.getDnaTemplate().length()) {
                    next.setEnabled(false);
                    int codonEnd = Math.min(transcribedBases[0] + 3, current.getDnaTemplate().length());
                    progress.setText("Transcription: matching DNA bases with RNA bases (A→U, T→A, C→G, G→C).");
                    Timer animation = new Timer(180, null);
                    activeAnimation[0] = animation;
                    animation.addActionListener(tick -> {
                        transcribedBases[0]++;
                        diagram.setProgress(transcribedBases[0], -1);
                        int baseIndex = transcribedBases[0] - 1;
                        progress.setText("Pairing base " + transcribedBases[0] + " of "
                                + current.getDnaTemplate().length() + ": DNA "
                                + current.getDnaTemplate().charAt(baseIndex) + " becomes mRNA "
                                + current.getMessengerRna().charAt(baseIndex) + ".");
                        if (transcribedBases[0] >= codonEnd) {
                            animation.stop();
                            activeAnimation[0] = null;
                            if (transcribedBases[0] == current.getDnaTemplate().length()) {
                                progress.setText("Transcription complete. Your mRNA strand is ready.");
                                setWrappedHint(explanation, "Transcription is complete. The mRNA is grouped into three-base codons for translation.");
                                next.setText("Begin translation");
                            } else {
                                progress.setText("Codon transcribed. Continue to build the mRNA strand.");
                            }
                            next.setEnabled(true);
                        }
                    });
                    animation.start();
                } else {
                    translating[0] = true;
                    next.setText("Translate next codon");
                    progress.setText("Translation: the ribosome reads one mRNA codon at a time.");
                    setWrappedHint(explanation, "Each codon specifies an amino acid. A stop codon tells the ribosome to finish.");
                    getRootPane().setDefaultButton(next);
                }
                return;
            }

            int codonIndex = translatedCodons[0];
            String codon = current.getCodon(codonIndex);
            String aminoAcid = current.translateCodon(codonIndex);
            if (translatedProtein.length() > 0) {
                translatedProtein.append("  ·  ");
            }
            translatedProtein.append(aminoAcid);
            translatedCodons[0]++;
            diagram.setProgress(transcribedBases[0], codonIndex);
            aminoAcids.setText(translatedProtein.toString());
            if ("AUG".equals(codon)) {
                setWrappedHint(explanation, "AUG is the start codon. It signals the ribosome to begin and codes for methionine (Met).");
            } else if ("Stop".equals(aminoAcid)) {
                setWrappedHint(explanation, codon
                        + " is a stop codon. It signals the ribosome to end translation; it does not add an amino acid.");
            } else {
                setWrappedHint(explanation, codon
                        + " is a codon (three mRNA bases) that codes for " + aminoAcid + ".");
            }

            if ("Stop".equals(aminoAcid)) {
                stopped[0] = true;
                next.setEnabled(false);
                play.setEnabled(false);
                diagram.stopAnimation();
                progress.setText("Stop codon reached. The ribosome releases the finished protein.");
            } else if (translatedCodons[0] >= current.getCodonCount()) {
                stopped[0] = true;
                next.setEnabled(false);
                play.setEnabled(false);
                diagram.stopAnimation();
                progress.setText("All codons translated. No stop codon was present in this sequence.");
            } else {
                progress.setText("Codon " + translatedCodons[0] + " of "
                        + current.getCodonCount() + " translated. Continue to reveal the next one.");
            }
        });

        play.addActionListener(event -> {
            if (playbackTimer[0] != null) {
                playbackTimer[0].stop();
                playbackTimer[0] = null;
                play.setText("Resume walkthrough");
                progress.setText("Walkthrough paused. Select Resume or continue one step at a time.");
                return;
            }

            if (lesson[0] == null) {
                start.doClick();
                if (lesson[0] == null) {
                    return;
                }
            }

            play.setText("Pause walkthrough");
            progress.setText("Playing the walkthrough. Select Pause to explore at your own pace.");
            Timer playback = new Timer(120, tick -> {
                if (stopped[0]) {
                    playbackTimer[0].stop();
                    playbackTimer[0] = null;
                    play.setText("Walkthrough complete");
                    return;
                }
                if (next.isEnabled() && activeAnimation[0] == null) {
                    next.doClick();
                }
            });
            playbackTimer[0] = playback;
            playback.start();
        });

        reset.addActionListener(event -> {
            if (activeAnimation[0] != null) {
                activeAnimation[0].stop();
                activeAnimation[0] = null;
            }
            diagram.stopAnimation();
            if (playbackTimer[0] != null) {
                playbackTimer[0].stop();
                playbackTimer[0] = null;
            }
            lesson[0] = null;
            transcribedBases[0] = 0;
            translatedCodons[0] = 0;
            translating[0] = false;
            stopped[0] = false;
            translatedProtein.setLength(0);
            diagram.reset();
            dnaInput.setEnabled(true);
            start.setEnabled(true);
            next.setEnabled(false);
            next.setText("Transcribe next codon");
            reset.setEnabled(false);
            play.setText("Play walkthrough");
            play.setEnabled(false);
            progress.setText("Step 1: DNA stores the instructions. Start to reveal complementary mRNA base pairs.");
            explanation.setText("Each group of three mRNA bases is a codon.");
            aminoAcids.setText("Amino acids will appear here after translation begins.");
            getRootPane().setDefaultButton(start);
            dnaInput.requestFocusInWindow();
        });

        body.add(instruction);
        body.add(dnaInput);
        body.add(sequenceHelp);
        body.add(controls);
        body.add(progress);
        body.add(diagramScroll);
        body.add(aminoAcids);
        body.add(Box.createVerticalStrut(8));
        body.add(hintPanel);
        body.add(Box.createVerticalGlue());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        JButton back = secondaryButton("Back to home");
        back.setMnemonic('B');
        back.addActionListener(event -> {
            if (activeAnimation[0] != null) {
                activeAnimation[0].stop();
            }
            if (playbackTimer[0] != null) {
                playbackTimer[0].stop();
            }
            diagram.stopAnimation();
            showHome();
        });
        actions.add(back);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(body, BorderLayout.CENTER);
        wrapper.add(actions, BorderLayout.SOUTH);
        page.add(wrapper, BorderLayout.CENTER);
        content.add(scrollPage(page), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
        getRootPane().setDefaultButton(start);
        SwingUtilities.invokeLater(dnaInput::requestFocusInWindow);
    }

    private void showPunnettTool() {
        content.removeAll();
        JPanel page = page();
        page.add(toolHeading("Monohybrid Punnett Square", "Inheritance", "Enter each parent's two alleles to see possible offspring outcomes."), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 16, 12));
        form.setOpaque(false);
        JTextField parent1 = new JTextField("Aa");
        JTextField parent2 = new JTextField("Aa");
        styleInput(parent1);
        styleInput(parent2);
        parent1.getAccessibleContext().setAccessibleDescription("Enter two alleles, for example Aa.");
        parent2.getAccessibleContext().setAccessibleDescription("Enter two alleles, for example Aa.");
        form.add(inputGroup("Parent 1 genotype", parent1));
        form.add(inputGroup("Parent 2 genotype", parent2));

        JPanel grid = new JPanel(new GridLayout(3, 3, 5, 5));
        grid.setOpaque(false);
        JLabel[][] cells = new JLabel[3][3];
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                cells[row][column] = new JLabel("", SwingConstants.CENTER);
                cells[row][column].setOpaque(true);
                cells[row][column].setBackground(Color.WHITE);
                cells[row][column].setForeground(TEXT);
                cells[row][column].setFont(new Font("SansSerif", Font.BOLD, 20));
                cells[row][column].setBorder(BorderFactory.createLineBorder(new Color(220, 229, 224)));
                cells[row][column].setPreferredSize(new Dimension(100, 58));
                grid.add(cells[row][column]);
            }
        }
        JPanel result = resultPanel();
        result.add(label("Possible offspring", 15, TEXT), BorderLayout.NORTH);
        result.add(grid, BorderLayout.CENTER);
        JLabel summary = label("", 14, MUTED);
        setWrappedHint(summary, "Enter both genotypes and calculate to see the ratios.");
        JLabel interpretation = label("", 13, MUTED);
        interpretation.setVerticalAlignment(SwingConstants.TOP);
        interpretation.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JPanel resultNotes = new JPanel();
        resultNotes.setOpaque(false);
        resultNotes.setLayout(new BoxLayout(resultNotes, BoxLayout.Y_AXIS));
        resultNotes.add(summary);
        resultNotes.add(interpretation);
        result.add(resultNotes, BorderLayout.SOUTH);
        result.setVisible(false);

        JButton calculate = primaryButton("Calculate outcomes");
        calculate.setMnemonic('C');
        getRootPane().setDefaultButton(calculate);
        calculate.addActionListener(event -> {
            try {
                char[] first = parseGenotype(parent1.getText(), "Parent 1");
                char[] second = parseGenotype(parent2.getText(), "Parent 2");
                PunnettSquareCalculator calculator = new PunnettSquareCalculator();
                String[][] square = calculator.calculatePunnettSquare(first[0], first[1], second[0], second[1]);
                Map<String, Integer> counts = calculator.calculateMonohybrid(first[0], first[1], second[0], second[1]);

                cells[0][0].setText("");
                cells[0][1].setText(String.valueOf(first[0]));
                cells[0][2].setText(String.valueOf(first[1]));
                cells[1][0].setText(String.valueOf(second[0]));
                cells[2][0].setText(String.valueOf(second[1]));
                cells[1][1].setText(square[0][0]);
                cells[1][2].setText(square[0][1]);
                cells[2][1].setText(square[1][0]);
                cells[2][2].setText(square[1][1]);

                int dominant = 0;
                for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                    if (Character.isUpperCase(entry.getKey().charAt(0))) {
                        dominant += entry.getValue();
                    }
                }
                setWrappedHint(summary, "Genotypes: " + counts + " | Phenotypes: " + dominant * 25
                        + "% dominant, " + (4 - dominant) * 25 + "% recessive");
                setWrappedHint(interpretation, "Hint: " + describeGenotypeOutcomes(counts)
                        + " These percentages describe the chance for each offspring; they are not guarantees "
                        + "for a family. This simple model assumes one gene with complete dominance.");
                result.setVisible(true);
                parent1.setBorder(normalInputBorder());
                parent2.setBorder(normalInputBorder());
            } catch (IllegalArgumentException e) {
                result.setVisible(false);
                JOptionPane.showMessageDialog(this, e.getMessage(), "Check parent genotypes", JOptionPane.WARNING_MESSAGE);
            }
        });

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(form);
        body.add(Box.createVerticalStrut(18));
        body.add(calculate);
        body.add(Box.createVerticalStrut(18));
        body.add(result);
        body.add(Box.createVerticalGlue());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(backButton());
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(body, BorderLayout.CENTER);
        wrapper.add(actions, BorderLayout.SOUTH);
        page.add(wrapper, BorderLayout.CENTER);
        content.add(scrollPage(page), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
        SwingUtilities.invokeLater(parent1::requestFocusInWindow);
    }

    private char[] parseGenotype(String genotype, String parent) {
        String value = genotype.trim();
        if (value.length() != 2 || !isAsciiLetter(value.charAt(0)) || !isAsciiLetter(value.charAt(1))) {
            throw new IllegalArgumentException(parent + " genotype must contain exactly two letters, such as Aa.");
        }
        return new char[]{value.charAt(0), value.charAt(1)};
    }

    private boolean isAsciiLetter(char value) {
        return (value >= 'A' && value <= 'Z') || (value >= 'a' && value <= 'z');
    }

    private void setWrappedHint(JLabel target, String text) {
        String escapedText = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        target.setText("<html><div style='width:640px'>" + escapedText + "</div></html>");
    }

    private String describeGenotypeOutcomes(Map<String, Integer> counts) {
        StringBuilder description = new StringBuilder();
        for (Map.Entry<String, Integer> outcome : counts.entrySet()) {
            if (description.length() > 0) {
                description.append("; ");
            }
            String genotype = outcome.getKey();
            String meaning;
            if (Character.isUpperCase(genotype.charAt(0)) && Character.isLowerCase(genotype.charAt(1))) {
                meaning = "heterozygous (one dominant and one recessive allele)";
            } else if (Character.isUpperCase(genotype.charAt(0))) {
                meaning = "homozygous dominant (two dominant alleles)";
            } else {
                meaning = "homozygous recessive (two recessive alleles)";
            }
            description.append(outcome.getValue()).append(" of 4 outcomes are ")
                    .append(genotype).append(", ").append(meaning);
        }
        description.append(". Any genotype with a dominant allele is predicted to show the dominant phenotype.");
        return description.toString();
    }

    private void runPopulationModel() {
        Double initialPopulation = requestDouble("Initial population:");
        if (initialPopulation == null) return;
        Double carryingCapacity = requestDouble("Carrying capacity:");
        if (carryingCapacity == null) return;
        Double growthRate = requestDouble("Growth rate:");
        if (growthRate == null) return;
        Integer timeSteps = requestInteger("Time steps:");
        if (timeSteps == null) return;

        try {
            double[] timeline = new PopulationSimulator().simulateLogisticGrowth(
                    initialPopulation, carryingCapacity, growthRate, timeSteps);
            JOptionPane.showMessageDialog(this,
                    "Population after " + timeSteps + " time steps: " + Math.round(timeline[timeSteps]),
                    "Population growth result", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | ArithmeticException e) {
            showModelError(e);
        }
    }

    private void runSirModel() {
        Double susceptible = requestDouble("Initial susceptible:");
        if (susceptible == null) return;
        Double infectious = requestDouble("Initial infectious:");
        if (infectious == null) return;
        Double recovered = requestDouble("Initial recovered:");
        if (recovered == null) return;
        Double beta = requestDouble("Infection rate (beta):");
        if (beta == null) return;
        Double gamma = requestDouble("Recovery rate (gamma):");
        if (gamma == null) return;
        Integer days = requestInteger("Number of days:");
        if (days == null) return;
        Double vaccination = requestDouble("Vaccination coverage (0 to 1):");
        if (vaccination == null) return;

        try {
            double[][] results = new EpidemicSirModel().simulateSirWithVaccination(
                    susceptible, infectious, recovered, beta, gamma, days, vaccination);
            JOptionPane.showMessageDialog(this,
                    "Day " + days + "\nSusceptible: " + Math.round(results[0][days])
                            + "\nInfectious: " + Math.round(results[1][days])
                            + "\nRecovered: " + Math.round(results[2][days]),
                    "Epidemic SIR result", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            showModelError(e);
        }
    }

    private Double requestDouble(String prompt) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, prompt, "Additional biology model",
                    JOptionPane.QUESTION_MESSAGE);
            if (input == null) return null;
            try {
                double value = Double.parseDouble(input.trim());
                if (!Double.isFinite(value)) throw new NumberFormatException();
                return value;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter a valid finite number.",
                        "Invalid number", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private Integer requestInteger(String prompt) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, prompt, "Additional biology model",
                    JOptionPane.QUESTION_MESSAGE);
            if (input == null) return null;
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter a whole number.",
                        "Invalid number", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void showModelError(Exception error) {
        JOptionPane.showMessageDialog(this, error.getMessage(),
                "Could not run model", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel inputGroup(String title, JTextField input) {
        JPanel group = new JPanel();
        group.setOpaque(false);
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        JLabel fieldLabel = label(title, 13, TEXT);
        fieldLabel.setLabelFor(input);
        group.add(fieldLabel);
        group.add(Box.createVerticalStrut(7));
        group.add(input);
        return group;
    }

    private JPanel page() {
        JPanel page = new BackgroundPanel();
        page.setLayout(new BorderLayout(0, 24));
        page.setBorder(BorderFactory.createEmptyBorder(34, 46, 30, 46));
        return page;
    }

    private static class BackgroundPanel extends JPanel {
        private BackgroundPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new java.awt.GradientPaint(
                    0, 0, new Color(250, 253, 250),
                    getWidth(), getHeight(), new Color(229, 243, 237)));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(new Color(177, 220, 196, 60));
            g.fillOval(getWidth() - 300, -120, 420, 320);
            g.setColor(new Color(166, 211, 221, 48));
            g.fillOval(-150, getHeight() - 210, 390, 280);
            g.setColor(new Color(255, 255, 255, 105));
            g.fillOval(getWidth() / 2 - 100, getHeight() - 95, 360, 170);
            g.dispose();
        }
    }

    private JScrollPane scrollPage(JPanel page) {
        JScrollPane scrollPane = new JScrollPane(page);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JPanel heading(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(label("BIOLAB  /  GENETICS", 12, GREEN));
        JLabel titleLabel = label(title, 30, TEXT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));
        panel.add(titleLabel);
        panel.add(label(subtitle, 14, MUTED));
        return panel;
    }

    private JPanel toolHeading(String title, String category, String subtitle) {
        JPanel panel = heading(title, subtitle);
        JLabel categoryLabel = label(category.toUpperCase(), 11, GREEN);
        categoryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panel.add(categoryLabel, 1);
        return panel;
    }

    private JPanel resultPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 232, 228)),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        return panel;
    }

    private void styleInput(JTextField input) {
        input.setFont(new Font("SansSerif", Font.PLAIN, 16));
        input.setForeground(TEXT);
        input.setBorder(normalInputBorder());
        input.setPreferredSize(new Dimension(180, 44));
    }

    private javax.swing.border.Border normalInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 224, 219)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    private JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(GREEN);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(17, 81, 57), 1),
                BorderFactory.createEmptyBorder(10, 17, 10, 17)));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setFocusPainted(true);
        button.setAlignmentX(LEFT_ALIGNMENT);
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(GREEN);
        button.setBackground(SECONDARY_BUTTON);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_BORDER, 1),
                BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setFocusPainted(true);
        return button;
    }

    private JButton backButton() {
        JButton button = secondaryButton("Back to home");
        button.setMnemonic('B');
        button.addActionListener(event -> showHome());
        return button;
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(this,
                "DNA to Protein walkthrough\nEnter the DNA template strand 3′ → 5′ using A, C, G, and T. "
                        + "Start with TAC so the mRNA begins with AUG. Example: TAC AAA ATT produces "
                        + "mRNA AUG UUU UAA, then Met · Phe · Stop.\n"
                        + "Start the walkthrough, transcribe each codon, then reveal translation one codon at a time.\n\n"
                        + "Punnett Square\nEnter each parent's two-letter genotype, such as Aa. Use the same gene letter in both genotypes.\n"
                        + "Uppercase represents dominant; lowercase represents recessive. Phenotype predictions assume complete dominance.\n\n"
                        + "These are related genetics topics, demonstrated as separate tools.",
                "BioLab help", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class InfographicPanel extends JPanel implements Scrollable {
        private static final String IMAGE_PATH = "biolab-genetics-infographic.png";
        private final BufferedImage infographic;
        private final String loadError;

        private InfographicPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(960, 640));
            setMinimumSize(new Dimension(300, 240));
            BufferedImage loadedImage = null;
            String error = null;
            try {
                loadedImage = loadInfographic();
            } catch (IOException e) {
                error = e.getMessage();
                System.err.println("Could not load BioLab welcome infographic: " + error);
            }
            infographic = loadedImage;
            loadError = error;
            getAccessibleContext().setAccessibleName(
                    "Educational infographic showing DNA to messenger RNA to ribosome to protein, and a Punnett square predicting inherited traits.");
        }

        private BufferedImage loadInfographic() throws IOException {
            InputStream input = BioLabFrontend.class.getResourceAsStream("/assets/" + IMAGE_PATH);
            if (input == null) {
                Path assetPath = Paths.get("assets", IMAGE_PATH);
                if (!Files.isRegularFile(assetPath)) {
                    throw new IOException("Place " + IMAGE_PATH + " in the project's assets folder.");
                }
                input = Files.newInputStream(assetPath);
            }

            try (InputStream stream = input) {
                BufferedImage image = ImageIO.read(stream);
                if (image == null) {
                    throw new IOException("The welcome infographic is not a readable image.");
                }
                return image;
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
            g.setColor(new Color(225, 232, 228));
            g.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));

            if (infographic == null) {
                g.setColor(TEXT);
                g.setFont(new Font("SansSerif", Font.BOLD, 18));
                g.drawString("BioLab learning infographic is unavailable.", 28, 48);
                g.setFont(new Font("SansSerif", Font.PLAIN, 14));
                g.setColor(MUTED);
                g.drawString(loadError, 28, 76);
            } else {
                double scale = Math.min(
                        (getWidth() - 24.0) / infographic.getWidth(),
                        (getHeight() - 24.0) / infographic.getHeight());
                int imageWidth = (int) Math.round(infographic.getWidth() * scale);
                int imageHeight = (int) Math.round(infographic.getHeight() * scale);
                int x = (getWidth() - imageWidth) / 2;
                int y = (getHeight() - imageHeight) / 2;
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(infographic, x, y, imageWidth, imageHeight, null);
            }
            g.dispose();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(visibleRect.height - 24, 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static class DNAProgressPanel extends JPanel {
        private static final int LEFT_LABEL_WIDTH = 142;
        private static final int CELL_WIDTH = 30;
        private static final int CELL_SPACING = 9;
        private static final int FIRST_CELL_X = LEFT_LABEL_WIDTH;
        private static final Color DNA_COLOR = new Color(225, 238, 250);
        private static final Color RNA_COLOR = new Color(225, 242, 232);
        private static final Color HIGHLIGHT = new Color(252, 240, 203);
        private GeneExpressionLesson lesson;
        private int revealedBases;
        private int activeCodon = -1;
        private double animationPhase;
        private final Timer animationTimer = new Timer(55, event -> {
            animationPhase += 0.16;
            repaint();
        });

        private DNAProgressPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(850, 156));
            setMinimumSize(new Dimension(520, 156));
            getAccessibleContext().setAccessibleName(
                    "Animated DNA template and complementary messenger RNA base-pairing diagram");
        }

        private void setLesson(GeneExpressionLesson lesson) {
            animationTimer.start();
            this.lesson = lesson;
            revealedBases = 0;
            activeCodon = -1;
            int diagramWidth = FIRST_CELL_X + lesson.getDnaTemplate().length() * (CELL_WIDTH + CELL_SPACING) + 18;
            setPreferredSize(new Dimension(Math.max(850, diagramWidth), 156));
            revalidate();
            repaint();
        }

        private void setProgress(int revealedBases, int activeCodon) {
            this.revealedBases = revealedBases;
            this.activeCodon = activeCodon;
            repaint();
        }

        private void reset() {
            stopAnimation();
            lesson = null;
            revealedBases = 0;
            activeCodon = -1;
            setPreferredSize(new Dimension(850, 156));
            revalidate();
            repaint();
        }

        private void stopAnimation() {
            animationTimer.stop();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(TEXT);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString("DNA template  3′ → 5′", 14, 50);
            g.drawString("mRNA strand  5′ → 3′", 14, 111);

            if (lesson == null) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 13));
                g.setColor(MUTED);
                g.drawString("Enter a template strand and start to build its complementary mRNA.", 14, 137);
                g.dispose();
                return;
            }

            String dna = lesson.getDnaTemplate();
            String rna = lesson.getMessengerRna();
            int polymeraseBase = Math.min(revealedBases, dna.length() - 1);
            int polymeraseX = FIRST_CELL_X + polymeraseBase * (CELL_WIDTH + CELL_SPACING);
            if (revealedBases < dna.length()) {
                int bounce = (int) Math.round(Math.sin(animationPhase) * 2);
                g.setColor(new Color(91, 147, 119));
                g.fillRoundRect(polymeraseX - 7, 8 + bounce, CELL_WIDTH + 14, 17, 9, 9);
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 9));
                g.drawString("RNA polymerase", polymeraseX - 3, 20 + bounce);
            }

            for (int i = 0; i < dna.length(); i++) {
                int x = FIRST_CELL_X + i * (CELL_WIDTH + CELL_SPACING);
                int codon = i / 3;
                boolean active = codon == activeCodon
                        || (activeCodon < 0 && i >= revealedBases && i < revealedBases + 3);

                if (active) {
                    g.setColor(HIGHLIGHT);
                    g.fillRoundRect(x - 4, 25, CELL_WIDTH + 8, 102, 10, 10);
                }
                if (codon == activeCodon) {
                    int pulse = (int) Math.round((Math.sin(animationPhase) + 1) * 2);
                    g.setColor(new Color(78, 145, 127, 55));
                    g.fillRoundRect(x - 6 - pulse, 88 - pulse, CELL_WIDTH * 3 + CELL_SPACING * 2 + 12 + pulse * 2,
                            42 + pulse * 2, 20, 20);
                    g.setColor(new Color(78, 145, 127));
                    g.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g.drawString("RIBOSOME", x + 2, 87 - pulse);
                }

                g.setColor(DNA_COLOR);
                g.fillOval(x, 35, CELL_WIDTH, CELL_WIDTH);
                g.setColor(new Color(112, 145, 174));
                g.drawOval(x, 35, CELL_WIDTH, CELL_WIDTH);
                drawCentered(g, String.valueOf(dna.charAt(i)), x + CELL_WIDTH / 2, 55,
                        new Font("Monospaced", Font.BOLD, 15), TEXT);

                if (i < revealedBases) {
                    g.setColor(new Color(160, 177, 166));
                    g.setStroke(new java.awt.BasicStroke(1.5f));
                    g.drawLine(x + CELL_WIDTH / 2, 67, x + CELL_WIDTH / 2, 94);
                    g.setColor(RNA_COLOR);
                    g.fillOval(x, 96, CELL_WIDTH, CELL_WIDTH);
                    g.setColor(new Color(116, 165, 133));
                    g.drawOval(x, 96, CELL_WIDTH, CELL_WIDTH);
                    drawCentered(g, String.valueOf(rna.charAt(i)), x + CELL_WIDTH / 2, 116,
                            new Font("Monospaced", Font.BOLD, 15), TEXT);
                } else {
                    g.setColor(new Color(211, 220, 215));
                    g.drawLine(x + CELL_WIDTH / 2, 69, x + CELL_WIDTH / 2, 91);
                }

                if (i % 3 == 2 && i < dna.length() - 1) {
                    int separator = x + CELL_WIDTH + CELL_SPACING / 2;
                    g.setColor(new Color(190, 201, 195));
                    g.drawLine(separator, 34, separator, 130);
                }
            }

            g.dispose();
        }

        private void drawCentered(Graphics2D g, String text, int centerX, int baseline,
                                  Font font, Color color) {
            g.setFont(font);
            g.setColor(color);
            g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
        }
    }

    private static class WelcomeIllustrationPanel extends JPanel {
        private static final Color INK = new Color(47, 73, 62);
        private static final Color SKIN_ONE = new Color(204, 148, 112);
        private static final Color SKIN_TWO = new Color(136, 91, 69);
        private static final Color SKIN_THREE = new Color(232, 183, 143);
        private static final Color SKIN_FOUR = new Color(170, 116, 87);
        private static final Color COAT = new Color(250, 252, 251);
        private static final Color NAVY = new Color(74, 103, 133);
        private static final Color TEAL = new Color(78, 145, 127);

        private WelcomeIllustrationPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(420, 350));
            setMinimumSize(new Dimension(260, 280));
            getAccessibleContext().setAccessibleName(
                    "Illustration of students, a teacher, and biology professionals learning together in a laboratory");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            double scaleX = getWidth() / 440.0;
            double scaleY = getHeight() / 350.0;
            g.scale(scaleX, scaleY);
            g.setColor(new Color(232, 244, 238));
            g.fill(new RoundRectangle2D.Float(0, 0, 440, 350, 30, 30));

            paintLabBackground(g);
            paintPerson(g, 52, 270, SKIN_ONE, new Color(63, 47, 43), NAVY, false);
            paintPerson(g, 137, 270, SKIN_TWO, new Color(47, 40, 37), COAT, true);
            paintPerson(g, 222, 270, SKIN_THREE, new Color(125, 78, 55), TEAL, true);
            paintPerson(g, 307, 270, SKIN_FOUR, new Color(45, 37, 34), COAT, true);
            paintPerson(g, 390, 270, SKIN_TWO, new Color(47, 40, 37), new Color(190, 130, 73), false);
            paintLearningProps(g);
            paintRoleLabels(g);
            g.dispose();
        }

        private void paintLabBackground(Graphics2D g) {
            g.setColor(new Color(255, 255, 255, 175));
            g.fill(new RoundRectangle2D.Float(24, 28, 132, 102, 14, 14));
            g.setColor(new Color(196, 220, 207));
            g.setStroke(new java.awt.BasicStroke(2f));
            g.drawLine(90, 29, 90, 129);
            g.drawLine(25, 79, 155, 79);

            g.setColor(new Color(185, 218, 198));
            g.fillOval(329, 39, 67, 67);
            g.setColor(new Color(119, 175, 145));
            g.setStroke(new java.awt.BasicStroke(3f));
            for (int i = 0; i < 3; i++) {
                int offset = i * 18;
                g.drawArc(337 + offset, 47, 35, 54, 35, 290);
                g.drawArc(337 + offset, 47, 35, 54, 215, 290);
            }
            g.setColor(new Color(161, 197, 174));
            g.setStroke(new java.awt.BasicStroke(1.5f));
            for (int y = 55; y < 97; y += 14) {
                g.drawLine(337, y, 390, y + 8);
            }

            g.setColor(new Color(214, 230, 219));
            g.fill(new RoundRectangle2D.Float(17, 246, 406, 16, 8, 8));
            g.setColor(new Color(191, 215, 199));
            g.fillRoundRect(31, 261, 8, 59, 5, 5);
            g.fillRoundRect(402, 261, 8, 59, 5, 5);
        }

        private void paintPerson(Graphics2D g, int centerX, int baseY, Color skin, Color hair,
                                 Color clothing, boolean labCoat) {
            int headY = baseY - 150;
            g.setColor(clothing);
            g.fillRoundRect(centerX - 29, baseY - 111, 58, 89, 20, 20);
            if (labCoat) {
                g.setColor(COAT);
                g.fillPolygon(new int[]{centerX - 22, centerX - 6, centerX, centerX + 6, centerX + 22,
                                centerX + 28, centerX + 27, centerX - 27},
                        new int[]{baseY - 105, baseY - 105, baseY - 92, baseY - 105, baseY - 105,
                                baseY - 22, baseY - 18, baseY - 18}, 8);
                g.setColor(new Color(207, 220, 213));
                g.drawLine(centerX, baseY - 91, centerX, baseY - 22);
                g.drawLine(centerX + 10, baseY - 59, centerX + 23, baseY - 59);
            }
            g.setColor(skin);
            g.fillRoundRect(centerX - 37, baseY - 102, 14, 60, 9, 9);
            g.fillRoundRect(centerX + 23, baseY - 102, 14, 60, 9, 9);

            g.setColor(skin);
            g.fillOval(centerX - 23, headY, 46, 52);
            g.setColor(hair);
            g.fillArc(centerX - 24, headY - 5, 48, 34, 0, 180);
            g.fillOval(centerX - 24, headY + 9, 9, 24);
            g.fillOval(centerX + 15, headY + 9, 9, 24);

            g.setColor(INK);
            g.fillOval(centerX - 10, headY + 23, 3, 4);
            g.fillOval(centerX + 7, headY + 23, 3, 4);
            g.setStroke(new java.awt.BasicStroke(1.4f));
            g.drawArc(centerX - 5, headY + 29, 11, 7, 195, 150);
        }

        private void paintLearningProps(Graphics2D g) {
            g.setColor(new Color(92, 146, 130));
            g.fillRoundRect(28, 207, 27, 35, 4, 4);
            g.setColor(new Color(245, 248, 243));
            g.fillRect(33, 212, 17, 24);
            g.setColor(new Color(92, 146, 130));
            g.drawLine(36, 219, 47, 219);
            g.drawLine(36, 224, 47, 224);

            g.setColor(new Color(240, 249, 246, 220));
            g.fillRoundRect(334, 192, 24, 45, 8, 8);
            g.setColor(new Color(83, 159, 139));
            g.setStroke(new java.awt.BasicStroke(2f));
            g.drawLine(341, 187, 351, 187);
            g.drawLine(346, 187, 346, 197);
            g.drawLine(338, 220, 354, 220);
            g.setColor(new Color(117, 192, 165));
            g.fillRoundRect(337, 211, 18, 8, 4, 4);
        }

        private void paintRoleLabels(Graphics2D g) {
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.setColor(INK);
            drawCentered(g, "STUDENT", 52, 291);
            drawCentered(g, "TEACHER", 137, 291);
            drawCentered(g, "BIOLOGIST", 222, 291);
            drawCentered(g, "SCIENTIST", 307, 291);
            drawCentered(g, "STUDENT", 390, 291);
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.setColor(MUTED);
            drawCentered(g, "Learning biology together", 220, 327);
        }

        private void drawCentered(Graphics2D g, String text, int centerX, int baseline) {
            g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
        }
    }

    private static class IllustrationPanel extends JPanel {
        private static final Color SOFT_GREEN = new Color(229, 242, 235);
        private static final Color SOFT_BLUE = new Color(231, 240, 249);
        private static final Color SOFT_GOLD = new Color(250, 241, 218);
        private static final Color INK = new Color(47, 73, 62);
        private final boolean rna;

        private IllustrationPanel(boolean rna) {
            this.rna = rna;
            setOpaque(false);
            setPreferredSize(new Dimension(320, 126));
            setMinimumSize(new Dimension(250, 126));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));
            getAccessibleContext().setAccessibleName(
                    rna ? "RNA codons translate into amino acids" : "Punnett square combines parent alleles");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            g.setColor(rna ? new Color(241, 248, 244) : new Color(245, 246, 251));
            g.fill(new RoundRectangle2D.Float(0, 0, width, height, 20, 20));

            if (rna) {
                paintRna(g, width, height);
            } else {
                paintPunnett(g, width, height);
            }
            g.dispose();
        }

        private void paintRna(Graphics2D g, int width, int height) {
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.setColor(new Color(103, 116, 110));
            g.drawString("RNA CODONS", 15, 20);
            g.drawString("AMINO ACID", width - 94, 20);

            String[] codons = {"AUG", "UUU", "UAA"};
            Color[] colors = {SOFT_GREEN, SOFT_BLUE, SOFT_GOLD};
            int x = 14;
            int y = 38;
            int pillWidth = Math.max(35, Math.min(46, (width - 145) / 3));
            for (int i = 0; i < codons.length; i++) {
                g.setColor(colors[i]);
                g.fill(new RoundRectangle2D.Float(x, y, pillWidth, 32, 12, 12));
                g.setColor(INK);
                g.setFont(new Font("Monospaced", Font.BOLD, 13));
                g.drawString(codons[i], x + (pillWidth - g.getFontMetrics().stringWidth(codons[i])) / 2, y + 21);
                x += pillWidth + 5;
            }

            int arrowStart = x + 1;
            int arrowEnd = width - 93;
            g.setColor(GREEN);
            g.setStroke(new java.awt.BasicStroke(2f));
            g.drawLine(arrowStart, y + 16, arrowEnd, y + 16);
            g.fillPolygon(new int[]{arrowEnd, arrowEnd - 7, arrowEnd - 7},
                    new int[]{y + 16, y + 11, y + 21}, 3);

            g.setColor(Color.WHITE);
            g.fillOval(width - 83, y - 2, 66, 36);
            g.setColor(GREEN);
            g.drawOval(width - 83, y - 2, 66, 36);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString("Met · Phe", width - 78, y + 20);

            g.setColor(MUTED);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString("three bases", 16, height - 14);
            g.drawString("codon → amino acid", width - 135, height - 14);
        }

        private void paintPunnett(Graphics2D g, int width, int height) {
            g.setColor(new Color(103, 116, 110));
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.drawString("PARENT 1", 133, 18);
            g.drawString("PARENT 2", 16, 73);

            int cell = 31;
            int startX = Math.max(103, (width - 4 * cell - 16) / 2);
            int startY = 26;
            String[][] values = {{"", "A", "a"}, {"A", "AA", "Aa"}, {"a", "Aa", "aa"}};

            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    int x = startX + column * cell;
                    int y = startY + row * cell;
                    if (row == 0 && column == 0) {
                        continue;
                    }
                    Color fill = Color.WHITE;
                    if (row > 0 && column > 0) {
                        fill = values[row][column].equals("aa") ? SOFT_GOLD : SOFT_GREEN;
                    } else {
                        fill = SOFT_BLUE;
                    }
                    g.setColor(fill);
                    g.fill(new RoundRectangle2D.Float(x, y, cell - 3, cell - 3, 8, 8));
                    g.setColor(new Color(215, 224, 219));
                    g.draw(new RoundRectangle2D.Float(x, y, cell - 3, cell - 3, 8, 8));
                    g.setColor(INK);
                    g.setFont(new Font("SansSerif", Font.BOLD, row == 0 || column == 0 ? 13 : 12));
                    String value = values[row][column];
                    g.drawString(value, x + (cell - 3 - g.getFontMetrics().stringWidth(value)) / 2, y + 19);
                }
            }

            g.setColor(MUTED);
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.drawString("Each box is one possible offspring genotype", 16, height - 13);
        }
    }
}
