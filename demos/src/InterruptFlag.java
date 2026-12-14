package mapdemo;

public class InterruptFlag {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(60_000);
                System.out.println("sleep 正常结束");
            } catch (InterruptedException ex) {
                System.out.println("sleep 抛出 InterruptedException，标记仍为 " + Thread.currentThread().isInterrupted());
                Thread.currentThread().interrupt();
                System.out.println("调用 interrupt() 之后，标记为 " + Thread.currentThread().isInterrupted());
                boolean cleared = Thread.interrupted();
                System.out.println("Thread.interrupted() 返回 " + cleared + "，之后标记为 " + Thread.currentThread().isInterrupted());
            }
        }, "worker");
        worker.start();
        worker.interrupt();
        worker.join();
    }
}
