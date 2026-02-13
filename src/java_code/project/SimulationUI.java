package cs330.project;

import javax.swing.*;
import java.awt.*;

public class SimulationUI extends JFrame {
    private JTextArea textArea;
    private JTextArea diskLogArea;

    private JLabel bufferLabel;
    private JTextArea memoryArea;  // Changed from JLabel to JTextArea
    private JLabel faultsLabel;
    private JLabel replacementsLabel;

    private boolean paused = false;
    private final Object pauseLock = new Object();

    public SimulationUI() {
        setTitle("OS Simulation Output");
        setSize(900, 600); // Increased window size for better layout
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Main log area
        textArea = new JTextArea();
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("System Log"));
        add(scrollPane, BorderLayout.CENTER);

        // Disk log area
        diskLogArea = new JTextArea(10, 20);
        diskLogArea.setEditable(false);
        JScrollPane diskScrollPane = new JScrollPane(diskLogArea);
        diskScrollPane.setBorder(BorderFactory.createTitledBorder("Backing Store"));
        add(diskScrollPane, BorderLayout.EAST);

        // Status components
        bufferLabel = new JLabel("Buffer:[]");

        memoryArea = new JTextArea("Memory:[]");
        memoryArea.setEditable(false);
        memoryArea.setLineWrap(true);
        memoryArea.setWrapStyleWord(true);
        JScrollPane memoryScrollPane = new JScrollPane(memoryArea);
        memoryScrollPane.setBorder(BorderFactory.createTitledBorder("Memory Usage"));

        faultsLabel = new JLabel("PageFaults: 0");
        replacementsLabel = new JLabel("PageReplacements: 0");

        // Pause button
        JButton pauseButton = new JButton("Pause");
        pauseButton.addActionListener(e -> {
            if (!paused) {
                paused = true;
                pauseButton.setText("Continue");
            } else {
                synchronized (pauseLock) {
                    paused = false;
                    pauseLock.notifyAll();
                }
                pauseButton.setText("Pause");
            }
        });

        // Bottom status panel
        JPanel statusPanel = new JPanel(new GridLayout(2, 3));
        statusPanel.add(bufferLabel);
        statusPanel.add(memoryScrollPane);
        statusPanel.add(faultsLabel);
        statusPanel.add(replacementsLabel);
        statusPanel.add(pauseButton);

        add(statusPanel, BorderLayout.SOUTH);
    }

    public void log(String message) {
        SwingUtilities.invokeLater(() -> {
            textArea.append(message + "\n");
        });
    }

    public void updateStatus(int[] buffer, int[] memory, int faults, int replacements) {
        SwingUtilities.invokeLater(() -> {
            bufferLabel.setText("Buffer: " + java.util.Arrays.toString(buffer));
            memoryArea.setText(java.util.Arrays.toString(memory));
            faultsLabel.setText("PageFaults: " + faults);
            replacementsLabel.setText("PageReplacements: " + replacements);
        });
    }

    public void waitIfPaused() {
        synchronized (pauseLock) {
            while (paused) {
                try {
                    pauseLock.wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public JTextArea getTextArea() {
        return textArea;
    }

    public JTextArea getDiskLogArea() {
        return diskLogArea;
    }
   public void setMemoryText(String memoryText) {
    SwingUtilities.invokeLater(() -> memoryArea.setText(memoryText));
}

}
