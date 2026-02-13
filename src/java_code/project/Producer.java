package cs330.project;

import java.util.Random;

import java.util.concurrent.Semaphore;  // If you're using Semaphores for buffer control


public class Producer extends Thread {
    private final int id;
    private final SharedData shared;
    private final SemaphoreWrapper empty, full, mutex;
    private final MemoryManager memory;
    private final SimulationUI ui;  // Add reference to SimulationUI

    public Producer(int id, SharedData shared, SemaphoreWrapper empty, SemaphoreWrapper full,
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
                ui.waitIfPaused();  // ⬅️ Wait if paused

                int item = (int) (Math.random() * 100); // produce random item

                memory.requestPage(item); // handle page request (includes swap if needed)

                empty.waitSem();
                mutex.waitSem();

                shared.buffer[shared.in] = item;
                shared.in = (shared.in + 1) % SharedData.BUFFER_SIZE;
                shared.count++;

                Logger.log("[Producer " + id + "] Inserted item: " + item + " into buffer.\n--------------------------------------------------------------------------------------------------------------------------\n");

                // Optional: update UI status
               ui.updateStatus(shared.buffer, memory.getMemoryArray(), memory.getPageFaults(), memory.getPageReplacements());

                mutex.signalSem();
                full.signalSem();

                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
