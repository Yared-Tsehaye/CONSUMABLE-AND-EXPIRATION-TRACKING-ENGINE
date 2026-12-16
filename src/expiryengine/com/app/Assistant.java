import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

public class Assistant {

    public static String askBashScript(String question, String imagePath) throws Exception {
        File script = new File("./assistant.sh");
        if (!script.exists()) {
            throw new IllegalStateException("assistant.sh not found in: " + new File(".").getAbsolutePath());
        }

        List<String> command = new ArrayList<>();
        command.add("/usr/bin/env");
        command.add("bash");
        command.add(script.getAbsolutePath());
        command.add(question);
        if (imagePath != null && !imagePath.isBlank()) {
            command.add(imagePath);
        }

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);

        Process process = pb.start();
        String output;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            output = reader.lines().collect(Collectors.joining("\n")).trim();
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("Script error (exit " + exitCode + "):\n" + output);
        }
        return output;
    }

    private static void openAssistantPopup(JFrame owner) {
        JDialog dialog = new JDialog(owner, "AI Assistance (Text + Image)", false);
        dialog.setSize(600, 460);
        dialog.setLocationRelativeTo(owner);

        final String[] selectedImagePath = { "" };

        JTextArea questionBox = new JTextArea(4, 45);
        questionBox.setLineWrap(true);
        questionBox.setWrapStyleWord(true);
        questionBox.setText("What do you see in this image? Explain clearly.");

        JLabel imageLabel = new JLabel("No image attached");
        JButton chooseImageBtn = new JButton("Choose Image");
        JButton clearImageBtn = new JButton("Remove Image");
        clearImageBtn.setEnabled(false);

        chooseImageBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Images (PNG, JPG, JPEG, WEBP, GIF)", "png", "jpg", "jpeg", "webp", "gif"));
            int result = chooser.showOpenDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                selectedImagePath[0] = file.getAbsolutePath();
                imageLabel.setText("Image: " + file.getName());
                clearImageBtn.setEnabled(true);
            }
        });

        clearImageBtn.addActionListener(e -> {
            selectedImagePath[0] = "";
            imageLabel.setText("No image attached");
            clearImageBtn.setEnabled(false);
        });

        JTextArea answerBox = new JTextArea(12, 45);
        answerBox.setLineWrap(true);
        answerBox.setWrapStyleWord(true);
        answerBox.setEditable(false);

        JButton askButton = new JButton("Send Question");
        askButton.addActionListener(e -> {
            String question = questionBox.getText().trim();
            String imagePath = selectedImagePath[0];

            if (question.isEmpty() && imagePath.isEmpty()) {
                answerBox.setText("Type a question or choose an image first.");
                return;
            }

            askButton.setEnabled(false);
            chooseImageBtn.setEnabled(false);
            answerBox.setText("Waiting for AI Assistant...");

            new Thread(() -> {
                try {
                    String answer = askBashScript(question, imagePath);
                    SwingUtilities.invokeLater(() -> {
                        answerBox.setText(answer);
                        askButton.setEnabled(true);
                        chooseImageBtn.setEnabled(true);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        answerBox.setText(ex.getMessage());
                        askButton.setEnabled(true);
                        chooseImageBtn.setEnabled(true);
                    });
                }
            }).start();
        });

        JPanel imageBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        imageBar.add(chooseImageBtn);
        imageBar.add(clearImageBtn);
        imageBar.add(imageLabel);

        JPanel topControls = new JPanel(new BorderLayout(6, 6));
        topControls.add(imageBar, BorderLayout.NORTH);
        topControls.add(askButton, BorderLayout.SOUTH);

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        topPanel.add(new JLabel("Your Question & Optional Image:"), BorderLayout.NORTH);
        topPanel.add(new JScrollPane(questionBox), BorderLayout.CENTER);
        topPanel.add(topControls, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        bottomPanel.add(new JLabel("Assistance Answer:"), BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(answerBox), BorderLayout.CENTER);

        dialog.setLayout(new BorderLayout());
        dialog.add(topPanel, BorderLayout.NORTH);
        dialog.add(bottomPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Launcher");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(280, 130);
            frame.setLocationRelativeTo(null);

            JButton openBtn = new JButton("AI Assistant");
            openBtn.addActionListener(e -> openAssistantPopup(frame));

            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 24));
            panel.add(openBtn);
            frame.add(panel);
            frame.setVisible(true);
        });
    }
}