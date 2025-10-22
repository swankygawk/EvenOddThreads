package org.threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class AlternatingPrinter {
    static class SharedPrinter {
        private int number = 0;
        private boolean isEvenTurn = true;

        private final int max;

        private final Lock lock = new ReentrantLock();
        private final Condition turn = lock.newCondition();

        public SharedPrinter(int max) {
            this.max = max;
        }

        public void printOdd() {
            while (number <= max) {
                lock.lock();
                try {
                    while (isEvenTurn) {
                        turn.await();
                    }

                    if (number > max) {
                        break;
                    }

                    System.out.println(Thread.currentThread().getName() + ": " + number);
                    number++;

                    isEvenTurn = true;
                    turn.signal();

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    lock.unlock();
                }
            }
        }

        public void printEven() {
            while (number <= max) {
                lock.lock();
                try {
                    while (!isEvenTurn) {
                        turn.await();
                    }

                    if (number > max) {
                        break;
                    }

                    System.out.println(Thread.currentThread().getName() + ": " + number);
                    number++;

                    isEvenTurn = false;
                    turn.signal();

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    lock.unlock();
                }
            }
        }
    }

    static class PrinterTask implements Runnable {
        private final SharedPrinter sharedPrinter;
        private final boolean isEvenTask;

        public PrinterTask(SharedPrinter sharedPrinter, boolean isEvenTask) {
            this.sharedPrinter = sharedPrinter;
            this.isEvenTask = isEvenTask;
        }

        @Override
        public void run() {
            if (isEvenTask) {
                sharedPrinter.printEven();
            }
            else {
                sharedPrinter.printOdd();
            }
        }
    }

    public static void main(String[] args) {
        final int max = 10;

        System.out.println("Alternating even-odd\n");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        SharedPrinter sharedPrinter = new SharedPrinter(max);

        try {
            executor.submit(new PrinterTask(sharedPrinter, false));
            executor.submit(new PrinterTask(sharedPrinter, true));
        } finally {
            executor.shutdown();

            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.err.println("Force shutdown");
                    executor.shutdownNow();
                }
            }  catch (InterruptedException e) {
                executor.shutdownNow();
            }
        }
    }
}
