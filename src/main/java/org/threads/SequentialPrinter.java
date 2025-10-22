package org.threads;

public class SequentialPrinter {
    static class EvenPrinter implements Runnable {
        private final int max;

        public EvenPrinter(int max) {
            this.max = max;
        }

        @Override
        public void run() {
            for (int i = 0; i <= max; i += 2) {
                System.out.println(Thread.currentThread().getName() + ": " + i);
            }
        }
    }

    static class OddPrinter implements Runnable {
        private final int max;

        public OddPrinter(int max) {
            this.max = max;
        }

        @Override
        public void run() {
            for (int i = 1; i <= max; i += 2) {
                System.out.println(Thread.currentThread().getName() + ": " + i);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("First even, then odd\n");
        final int max = 10;

        Thread evenThread = new Thread(new EvenPrinter(max), "Even Thread");
        Thread oddThread = new Thread(new OddPrinter(max), "Odd Thread");

        evenThread.start();
        evenThread.join();

        System.out.println();

        oddThread.start();
    }
}
