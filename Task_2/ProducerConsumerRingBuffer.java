public class ProducerConsumerRingBuffer {

    public static class RingBuffer<T> {
        private final Object[] data;
        private final int capacity;
        private int head = 0; 
        private int tail = 0; 
        private int count = 0; 

        public RingBuffer(int capacity) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("Capacity must be > 0");
            }
            this.capacity = capacity;
            this.data = new Object[capacity];
        }

        public synchronized void put(T value) throws InterruptedException {
            while (count == capacity) {
                wait();
            }
            data[tail] = value;
            tail = (tail + 1) % capacity; 
            count++;
            notifyAll();
        }

        @SuppressWarnings("unchecked")
        public synchronized T take() throws InterruptedException {
            while (count == 0) {
                wait();
            }
            T value = (T) data[head];
            data[head] = null;
            head = (head + 1) % capacity; 
            count--;
            notifyAll();
            return value;
        }
    }

    public static class Producer implements Runnable {
        private final RingBuffer<String> buffer;
        private final int id;

        public Producer(RingBuffer<String> buffer, int id) {
            this.buffer = buffer;
            this.id = id;
        }

        @Override
        public void run() {
            int i = 0;
            try {
                while (true) {
                    String message = "Потiк No " + id + " згенерував повiдомлення " + i;
                    buffer.put(message);
                    i++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static class Translator implements Runnable {
        private final RingBuffer<String> inputBuffer;
        private final RingBuffer<String> outputBuffer;
        private final int id;

        public Translator(RingBuffer<String> inputBuffer, RingBuffer<String> outputBuffer, int id) {
            this.inputBuffer = inputBuffer;
            this.outputBuffer = outputBuffer;
            this.id = id;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String original = inputBuffer.take();
                    String transformed = "Потiк No " + id + " переклав повiдомлення: " + original;
                    outputBuffer.put(transformed);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        RingBuffer<String> buffer1 = new RingBuffer<>(50);
        RingBuffer<String> buffer2 = new RingBuffer<>(50);

        for (int i = 0; i < 5; i++) {
            Thread producerThread = new Thread(new Producer(buffer1, i));
            producerThread.setDaemon(true); 
            producerThread.start();
        }

        for (int i = 0; i < 2; i++) {
            Thread translatorThread = new Thread(new Translator(buffer1, buffer2, i));
            translatorThread.setDaemon(true); 
            translatorThread.start();
        }

        try {
            for (int i = 0; i < 100; i++) {
                String msg = buffer2.take();
                System.out.println("Головний потiк прочитав: " + msg);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
