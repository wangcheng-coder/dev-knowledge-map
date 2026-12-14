package mapdemo;

/**
 * JDK 17 没有正式的 Thread.ofVirtual()。这里用一根载体，
 * 把套接字阻塞让出载体、以及在监视器里阻塞钉住载体，打印成固定顺序。
 */
public class VirtualThreadSchedule {
    static final class Carrier {
        String mounted = "空闲";
        boolean pinned;

        void mount(String task) {
            if (pinned) {
                throw new IllegalStateException("载体被钉住时不能挂上 " + task);
            }
            mounted = task;
            System.out.println("载体 carrier-1 挂上 " + task);
        }

        void yieldOnSocket(String task) {
            if (!task.equals(mounted) || pinned) {
                throw new IllegalStateException(task);
            }
            System.out.println(task + " 读套接字，阻塞并让出 carrier-1");
            mounted = "空闲";
        }

        void finish(String task, int result) {
            if (!task.equals(mounted) || pinned) {
                throw new IllegalStateException(task);
            }
            System.out.println(task + " 算完，结果=" + result);
            mounted = "空闲";
        }

        void pinInMonitor(String task) {
            if (!task.equals(mounted) || pinned) {
                throw new IllegalStateException(task);
            }
            pinned = true;
            System.out.println(task + " 持有监视器后阻塞，钉住 carrier-1");
        }

        void leaveMonitor(String task) {
            if (!task.equals(mounted) || !pinned) {
                throw new IllegalStateException(task);
            }
            pinned = false;
            mounted = "空闲";
            System.out.println(task + " 退出监视器，放开 carrier-1");
        }
    }

    public static void main(String[] args) {
        Carrier carrier = new Carrier();
        System.out.println("场景1 套接字阻塞让出载体");
        carrier.mount("vt-A");
        carrier.yieldOnSocket("vt-A");
        carrier.mount("vt-B");
        carrier.finish("vt-B", 1 + 1);
        carrier.mount("vt-A");
        if (!"vt-A".equals(carrier.mounted)) {
            throw new IllegalStateException(carrier.mounted);
        }
        System.out.println("vt-A 读到字节=" + (4 * 2));
        carrier.mounted = "空闲";

        System.out.println("场景2 synchronized 钉住载体");
        carrier.mount("vt-C");
        carrier.pinInMonitor("vt-C");
        if (carrier.pinned) {
            System.out.println("vt-D 已经就绪，载体仍被钉住，所以还没开始");
        } else {
            carrier.mount("vt-D");
        }
        carrier.leaveMonitor("vt-C");
        carrier.mount("vt-D");
        carrier.finish("vt-D", 2 * 2);
    }
}
