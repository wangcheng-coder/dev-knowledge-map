package mapdemo;

/**
 * JDK 17 没有 ScopedValue。预览从 JDK 21 开始，JDK 25 的 JEP 506 才定为正式 API。
 * 这里用一层绑定把四件事的顺序固定下来：这次调用里读得到，离开就没有了；
 * 嵌套重绑只盖住内层；结构化子任务看得见，线程池任务看不见；
 * ThreadLocal 忘了 remove 会留给下一个任务。
 */
public class ScopedBinding {
    static final class Binding {
        private String value = "";
        private int depth;

        void run(String next, Runnable body) {
            String previous = value;
            int previousDepth = depth;
            value = next;
            depth = previousDepth + 1;
            System.out.println("进入 深度=" + depth + " 绑定=" + value);
            try {
                body.run();
            } finally {
                value = previous;
                depth = previousDepth;
                if (depth == 0) {
                    System.out.println("离开 深度=0 绑定=无");
                } else {
                    System.out.println("离开 深度=" + depth + " 绑定=" + value);
                }
            }
        }

        void read(String who) {
            if (depth == 0) {
                System.out.println(who + " 读取失败 未绑定");
                return;
            }
            System.out.println(who + " 读到=" + value);
        }
    }

    /** 线程池任务不继承父作用域的绑定，所以它只有自己的一份空绑定。 */
    static final class PoolTask {
        private final Binding own = new Binding();

        void read() {
            own.read("线程池任务");
        }
    }

    static final class WorkerLocal {
        private String user = "";
        private boolean present;

        void set(String next) {
            user = next;
            present = true;
        }

        void remove(String who) {
            user = "";
            present = false;
            System.out.println(who + " remove");
        }

        void read(String task) {
            System.out.println(task + " 读到=" + (present ? user : "无"));
        }
    }

    public static void main(String[] args) {
        Binding request = new Binding();

        System.out.println("场景1 绑定只在这次调用里");
        request.read("进入前");
        request.run("request-1", new Runnable() {
            public void run() {
                request.read("处理中");
                request.read("同一次调用里的子任务");
            }
        });
        request.read("离开后");

        System.out.println("场景2 嵌套重绑只盖住内层");
        request.run("request-1", new Runnable() {
            public void run() {
                request.read("外层");
                request.run("request-2", new Runnable() {
                    public void run() {
                        request.read("内层");
                    }
                });
                request.read("内层结束");
            }
        });

        System.out.println("场景3 线程池任务不继承这次绑定");
        request.run("request-9", new Runnable() {
            public void run() {
                request.read("结构化子任务");
                new PoolTask().read();
            }
        });
        request.read("作用域结束后的后续任务");

        System.out.println("场景4 线程本地忘了 remove");
        WorkerLocal local = new WorkerLocal();
        local.set("alice");
        local.read("任务A");
        local.read("任务B");
        local.remove("任务B");
        local.read("任务C");
    }
}
