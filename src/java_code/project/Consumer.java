package cs330.project;

public class Consumer extends Thread {
    private final int id;
    private final SharedData shared;
    private final SemaphoreWrapper empty, full, mutex;
    private final MemoryManager memory;
    private final SimulationUI ui;  // Add reference to SimulationUI

    public Consumer(int id, SharedData shared, SemaphoreWrapper empty, SemaphoreWrapper full,
                    SemaphoreWrapper mutex, MemoryManager memory, SimulationUI ui) {
        this.id = id;
        this.shared = shared;
        this.empty = empty;
        this.full = full;
        this.mutex = mutex;
        this.memory = memory;
        this.ui = ui;  // Assign SimulationUI instance
    }
   public void run() {
        while (true) {
            try {
                ui.waitIfPaused();  // ⬅️ Pause check before consuming

                full.waitSem();
                mutex.waitSem();

                int item = shared.buffer[shared.out];
                shared.buffer[shared.out] = -1;     // Clear buffer
                memory.removePage(item);           // Tell memory to remove this page


                memory.requestPage(item); // handle page access (includes swap if needed)

                Logger.log("[Consumer " + id + "] Consumed item: " + item + " from buffer.\n--------------------------------------------------------------------------------------------------------------------------\n");

                // Optional: update the GUI
                ui.updateStatus(shared.buffer, memory.getMemoryArray(), memory.getPageFaults(), memory.getPageReplacements());

                mutex.signalSem();
                empty.signalSem();

                Thread.sleep(1500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
