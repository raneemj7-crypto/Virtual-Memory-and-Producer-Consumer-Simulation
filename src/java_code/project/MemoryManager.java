package cs330.project;

import java.util.*;
import javax.swing.*;

import java.util.*;
import javax.swing.*;

public class MemoryManager {
    private SharedData shared;
    private String policy;
    private Map<Integer, Integer> pageTable;
    private Queue<Integer> frameQueue;
    private JTextArea logArea;
    private BackingStore disk;
    private Set<Integer> usedFrames = new HashSet<>();
    private SimulationUI ui;

    public MemoryManager(SharedData shared, String policy, JTextArea logArea, BackingStore disk, SimulationUI ui) {
        this.shared = shared;
        this.policy = policy;
        this.pageTable = new HashMap<>();
        this.frameQueue = new LinkedList<>();
        this.logArea = logArea;
        this.disk = disk;
        this.ui = ui;
    }

    public void requestPage(int item) {
        int pageID = item / SharedData.PAGE_SIZE;

        logToConsole("🟡 Requesting item: " + item + " → Page ID: " + pageID);
        logToConsole("🔍 Current usedFrames: " + usedFrames);

        synchronized (this) {
            if (usedFrames.contains(pageID)) {
                logToConsole("✅ Page " + pageID + " is already in RAM. No page fault.");
                updateGUI();
                return;
            }

            shared.page_faults++;
            logToConsole("❌ PAGE FAULT! Page " + pageID + " was not in RAM. Faults: " + shared.page_faults);

            // Eviction
            if (usedFrames.size() >= SharedData.MAX_PAGES) {
                int evictedPage;

                if (policy.equals("FIFO")) {
                    evictedPage = frameQueue.poll();
                } else { // LRU
                    evictedPage = pageTable.entrySet()
                                           .stream()
                                           .max(Map.Entry.comparingByValue())
                                           .get()
                                           .getKey();
                    pageTable.remove(evictedPage);
                }

                usedFrames.remove(evictedPage);
                disk.writePage(evictedPage);
                 shared.page_replacements++; // ✅ Count replacements separately
                logToConsole("🔁 [Eviction] Page " + evictedPage + " evicted to disk. Total replacements: " + shared.page_replacements);
            }

            // Load new page
            disk.readPage(pageID);
            usedFrames.add(pageID);

            if (policy.equals("FIFO")) {
                frameQueue.add(pageID);
            }

            if (policy.equals("LRU")) {
                pageTable.put(pageID, 0);
                incrementAgesExcept(pageID);
            }

            updateMemoryUsage();
            logToConsole("✅ Page " + pageID + " loaded. RAM now: " + usedFrames);
            disk.deletePage(pageID);
            updateGUI();
        }
    }

    private void incrementAgesExcept(int freshPageID) {
        for (Map.Entry<Integer, Integer> entry : pageTable.entrySet()) {
            if (entry.getKey() != freshPageID) {
                pageTable.put(entry.getKey(), entry.getValue() + 1);
            }
        }
    }

    private void updateMemoryUsage() {
        Arrays.fill(shared.frame, -1);
        int i = 0;
        for (int pageID : usedFrames) {
            if (i < shared.frame.length) {
                shared.frame[i++] = pageID;
            }
        }
    }

    private void updateGUI() {
        if (ui != null) {
ui.updateStatus(shared.buffer.clone(), shared.frame.clone(), shared.page_faults, shared.page_replacements);
        }
    }

    private void logToConsole(String message) {
        Logger.log(message);
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public int[] getMemoryArray() {
        return shared.frame.clone();
    }

    public int getPageFaults() {
        return shared.page_faults;
    }
    
    
    public int getPageReplacements() {
        return shared.page_replacements;
    }
    
public void removePage(int page) {
    if (usedFrames.contains(page)) {
        usedFrames.remove(page);
        frameQueue.remove(page);
        pageTable.remove(page); // Optional: tidy up

        Logger.log("Memory: Page " + page + " removed from memory by consumer.");

        // Update memory area in the UI
        if (ui != null) {
            StringBuilder memoryDisplay = new StringBuilder();
            for (Integer frame : usedFrames) {
                memoryDisplay.append("Page ").append(frame).append("\n");
            }
            ui.setMemoryText(memoryDisplay.toString());
        }
    }
}



}
