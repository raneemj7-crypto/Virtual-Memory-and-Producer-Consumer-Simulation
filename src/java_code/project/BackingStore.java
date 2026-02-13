package cs330.project;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import javax.swing.*;

public class BackingStore {
    private Map<Integer, String> disk = new HashMap<>();
    private JTextArea diskLogArea;

    public void setLogArea(JTextArea area) {
        this.diskLogArea = area;
    }

    public void writePage(int pageID) {
        disk.put(pageID, "Page " + pageID);
        updateLog();
    }

    public void deletePage(int pageID) {
        disk.remove(pageID);
        updateLog();
    }

    public void readPage(int pageID) {
        // Simulate reading (no-op in this case)
    }

    private void updateLog() {
        if (diskLogArea != null) {
            SwingUtilities.invokeLater(() -> {
                StringBuilder log = new StringBuilder("📁 Backing Store:\n");
                for (String page : disk.values()) {
                    log.append("➤ ").append(page).append("\n");
                }
                diskLogArea.setText(log.toString());
                writeToFile("backing_store_log.txt");  // Write to file after updating log
            });
        }
    }

    // Method to write the current backing store contents to a file
    private void writeToFile(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            for (String page : disk.values()) {
                writer.write("➤ " + page + "\n");
            }
            writer.write("----------------------------------------------------\n");  // Add a separator for clarity
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
