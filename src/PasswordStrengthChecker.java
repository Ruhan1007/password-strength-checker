
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.security.SecureRandom;

public class PasswordStrengthChecker extends JFrame {

    private JPasswordField passwordField;
    private JProgressBar strengthBar;
    private JLabel strengthLabel, scoreLabel, suggestionLabel;
    private JLabel[] checks;
    private JCheckBox showPassword;
    private JButton themeButton;

    private boolean darkMode = false;

    private Color background, card, foreground, muted;
    private Color inputBackground, borderColor, accent;

    private final Color green = new Color(37, 155, 105);
    private final Color orange = new Color(205, 135, 45);
    private final Color red = new Color(205, 75, 75);

    private JPanel mainPanel;
    private JPanel contentPanel;

    private final String[] criteria = {
        "At least 8 characters",
        "At least 12 characters",
        "Contains an uppercase letter",
        "Contains a number",
        "Contains a special character"
    };

    public PasswordStrengthChecker() {
        setTitle("Password Strength Checker");
        setSize(850, 800);
        setMinimumSize(new Dimension(650, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeTheme();
        buildInterface();
    }

    private void initializeTheme() {
        if (darkMode) {
            background = new Color(30, 33, 39);
            card = new Color(40, 44, 52);
            foreground = new Color(235, 237, 242);
            muted = new Color(165, 171, 182);
            inputBackground = new Color(31, 35, 42);
            borderColor = new Color(64, 70, 81);
            accent = new Color(105, 155, 220);
        } else {
            background = new Color(244, 245, 247);
            card = Color.WHITE;
            foreground = new Color(39, 45, 55);
            muted = new Color(115, 123, 135);
            inputBackground = new Color(249, 250, 252);
            borderColor = new Color(224, 227, 232);
            accent = new Color(55, 112, 180);
        }
    }

    private JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(card);
        panel.setBorder(new CompoundBorder(
            new LineBorder(borderColor, 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        return panel;
    }

    private JLabel createLabel(String text, int size, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI",
            bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(foreground);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void buildInterface() {

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);
        mainPanel.setBorder(new EmptyBorder(25, 30, 20, 30));

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(background);

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel title = createLabel("Password Strength Checker", 25, true);
        JLabel subtitle = createLabel(
            "Evaluate and improve your password security.", 13, false
        );
        subtitle.setForeground(muted);

        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);

        themeButton = new JButton("Switch to Dark Mode");
        styleButton(themeButton, accent);
        themeButton.addActionListener(e -> toggleTheme());

        header.add(heading, BorderLayout.WEST);
        header.add(themeButton, BorderLayout.EAST);

        // PASSWORD INPUT CARD

        JPanel inputCard = createCard();

        inputCard.add(createLabel("PASSWORD", 12, true));
        inputCard.add(Box.createVerticalStrut(14));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setBackground(inputBackground);
        passwordField.setForeground(foreground);
        passwordField.setCaretColor(foreground);
        passwordField.setBorder(new CompoundBorder(
            new LineBorder(borderColor, 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));
        passwordField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 46)
        );
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField.getDocument().addDocumentListener(
            new DocumentListener() {
                public void insertUpdate(DocumentEvent e) {
                    evaluatePassword();
                }
                public void removeUpdate(DocumentEvent e) {
                    evaluatePassword();
                }
                public void changedUpdate(DocumentEvent e) {
                    evaluatePassword();
                }
            }
        );

        inputCard.add(passwordField);
        inputCard.add(Box.createVerticalStrut(10));

        showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);
        showPassword.setForeground(muted);
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        showPassword.addActionListener(e ->
            passwordField.setEchoChar(
                showPassword.isSelected() ? (char) 0 : '\u2022'
            )
        );

        inputCard.add(showPassword);

        // STRENGTH CARD

        JPanel strengthCard = createCard();

        JPanel strengthHeader = new JPanel(new BorderLayout());
        strengthHeader.setOpaque(false);

        JLabel strengthTitle = createLabel("Password strength", 15, true);

        strengthLabel = new JLabel("Waiting for password");
        strengthLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        strengthLabel.setForeground(muted);

        strengthHeader.add(strengthTitle, BorderLayout.WEST);
        strengthHeader.add(strengthLabel, BorderLayout.EAST);

        strengthCard.add(strengthHeader);
        strengthCard.add(Box.createVerticalStrut(15));

        strengthBar = new JProgressBar(0, 5);
        strengthBar.setValue(0);
        strengthBar.setStringPainted(false);
        strengthBar.setBackground(inputBackground);
        strengthBar.setForeground(accent);
        strengthBar.setBorderPainted(false);
        strengthBar.setPreferredSize(new Dimension(400, 12));
        strengthBar.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 12)
        );
        strengthBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        strengthCard.add(strengthBar);
        strengthCard.add(Box.createVerticalStrut(10));

        scoreLabel = createLabel("Security score: 0 / 5", 12, false);
        scoreLabel.setForeground(muted);
        strengthCard.add(scoreLabel);

        // CHECKLIST CARD

        JPanel checklistCard = createCard();

        checklistCard.add(createLabel("SECURITY REQUIREMENTS", 12, true));
        checklistCard.add(Box.createVerticalStrut(16));

        JPanel checksPanel = new JPanel(new GridLayout(0, 2, 15, 14));
        checksPanel.setOpaque(false);
        checksPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        checksPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 110)
        );

        checks = new JLabel[5];

        for (int i = 0; i < criteria.length; i++) {
            checks[i] = new JLabel("○  " + criteria[i]);
            checks[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            checks[i].setForeground(muted);
            checksPanel.add(checks[i]);
        }

        checklistCard.add(checksPanel);

        // SUGGESTION CARD

        JPanel suggestionCard = createCard();

        suggestionCard.add(createLabel("SECURITY TIPS", 12, true));
        suggestionCard.add(Box.createVerticalStrut(12));

        suggestionLabel = createLabel(
            "Enter a password to receive suggestions.", 12, false
        );
        suggestionLabel.setForeground(muted);

        suggestionCard.add(suggestionLabel);

        // BUTTONS

        JPanel buttons = new JPanel(new GridLayout(1, 3, 12, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 43)
        );

        JButton generateButton = new JButton("Generate Password");
        JButton copyButton = new JButton("Copy Password");
        JButton resetButton = new JButton("Reset");

        styleButton(generateButton, accent);
        styleButton(copyButton, new Color(75, 125, 145));
        styleButton(resetButton, muted);

        generateButton.addActionListener(e -> generatePassword());
        copyButton.addActionListener(e -> copyPassword());

        resetButton.addActionListener(e -> {
            passwordField.setText("");
            showPassword.setSelected(false);
            passwordField.setEchoChar('\u2022');
        });

        buttons.add(generateButton);
        buttons.add(copyButton);
        buttons.add(resetButton);

        // ASSEMBLE INTERFACE

        contentPanel.add(header);
        contentPanel.add(Box.createVerticalStrut(25));
        contentPanel.add(inputCard);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(strengthCard);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(checklistCard);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(suggestionCard);
        contentPanel.add(Box.createVerticalStrut(18));
        contentPanel.add(buttons);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(background);
        scrollPane.getViewport().setBackground(background);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setContentPane(mainPanel);
        evaluatePassword();
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 8, 11, 8));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void evaluatePassword() {

        if (passwordField == null) return;

        String password = new String(passwordField.getPassword());

        boolean[] results = {
            password.length() >= 8,
            password.length() >= 12,
            password.matches("(?s).*\\p{Lu}.*"),
            password.matches("(?s).*\\d.*"),
            password.matches("(?s).*[^a-zA-Z0-9\\s].*")
        };

        int score = 0;

        for (int i = 0; i < results.length; i++) {
            if (results[i]) {
                score++;
                checks[i].setText("[PASS]  " + criteria[i]);
                checks[i].setForeground(green);
            } else {
                checks[i].setText("[  ]  " + criteria[i]);
                checks[i].setForeground(muted);
            }
        }

        strengthBar.setValue(score);
        scoreLabel.setText("Security score: " + score + " / 5");

        Color resultColor;
        String result;

        if (password.isEmpty()) {
            result = "Waiting for password";
            resultColor = muted;
        } else if (score <= 1) {
            result = "Very Weak";
            resultColor = red;
        } else if (score == 2) {
            result = "Weak";
            resultColor = orange;
        } else if (score == 3) {
            result = "Moderate";
            resultColor = orange;
        } else if (score == 4) {
            result = "Strong";
            resultColor = accent;
        } else {
            result = "Very Strong";
            resultColor = green;
        }

        strengthLabel.setText(result);
        strengthLabel.setForeground(resultColor);
        strengthBar.setForeground(resultColor);

        StringBuilder tips = new StringBuilder("<html>");

        if (password.isEmpty()) {
            tips.append("Enter a password to receive suggestions.");
        } else {
            if (!results[0])
                tips.append("• Use at least 8 characters.<br>");
            if (!results[1])
                tips.append("• Consider using 12 or more characters.<br>");
            if (!results[2])
                tips.append("• Add an uppercase letter.<br>");
            if (!results[3])
                tips.append("• Include a number.<br>");
            if (!results[4])
                tips.append("• Include a special character.<br>");

            if (score == 5)
                tips.append("All five checks passed. Great work!");
        }

        tips.append("</html>");
        suggestionLabel.setText(tips.toString());
    }

    private void generatePassword() {

        String upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        String lower = "abcdefghijkmnopqrstuvwxyz";
        String digits = "23456789";
        String symbols = "@#$%&*!?";
        String all = upper + lower + digits + symbols;

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(symbols.charAt(random.nextInt(symbols.length())));

        while (password.length() < 14) {
            password.append(all.charAt(random.nextInt(all.length())));
        }

        char[] chars = password.toString().toCharArray();

        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        showPassword.setSelected(false);
        passwordField.setEchoChar('\u2022');
        passwordField.setText(new String(chars));
    }

    private void copyPassword() {

        String password = new String(passwordField.getPassword());

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter or generate a password first.");
            return;
        }

        Toolkit.getDefaultToolkit().getSystemClipboard()
            .setContents(new StringSelection(password), null);

        JOptionPane.showMessageDialog(this,
            "Password copied successfully.");
    }

    private void toggleTheme() {

        String password = new String(passwordField.getPassword());
        boolean visible = showPassword.isSelected();

        darkMode = !darkMode;
        initializeTheme();

        buildInterface();

        passwordField.setText(password);
        showPassword.setSelected(visible);
        passwordField.setEchoChar(visible ? (char) 0 : '\u2022');

        themeButton.setText(
            darkMode ? "Switch to Light Mode" : "Switch to Dark Mode"
        );

        evaluatePassword();
        revalidate();
        repaint();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            PasswordStrengthChecker app =
                new PasswordStrengthChecker();

            app.setVisible(true);
        });
    }
}
