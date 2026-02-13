package cs330.project;

import javax.swing.*;

public class CS330Project {

    public static void main(String[] args) {
        String[] options = {"FIFO", "LRU"};
        int choice = JOptionPane.showOptionDialog(
                null,
                "Select Page Replacement Policy:",
                "Choose Algorithm",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        // Set up GUI
        SimulationUI ui = new SimulationUI();
        ui.setVisible(true);

        // Connect logger to UI
        JTextArea logArea = ui.getTextArea();
        Logger.setTextArea(logArea);

        // Init shared objects
        SharedData shared = new SharedData();
        SemaphoreWrapper empty = new SemaphoreWrapper(SharedData.BUFFER_SIZE);
        SemaphoreWrapper full = new SemaphoreWrapper(0);
        SemaphoreWrapper mutex = new SemaphoreWrapper(1);

        // Init Backing Store and connect it to the GUI
        BackingStore disk = new BackingStore();
        disk.setLogArea(ui.getDiskLogArea());  // ✅ Connects backing store log to UI

        // Memory Manager with FIFO or LRU
        String selectedPolicy = choice == 0 ? "FIFO" : "LRU";
        MemoryManager memory = new MemoryManager(shared, selectedPolicy, logArea, disk, ui);

     for (int i = 1; i <= 1; i++) {
            new Producer(i, shared, empty, full, mutex, memory, ui).start();  // ✅ pass ui
            new Consumer(i, shared, empty, full, mutex, memory, ui).start();  // ✅ pass ui
        }
    }
}
