package mapdemo;

/**
 * Stream Gatherers 在 JDK 22、23 是预览，JDK 24 起稳定。
 * JDK 17 没有 Stream.gather。这里用固定窗口把两件事固定下来：
 * 窗口凑满才向下游交出，收尾还要交出剩余；
 * 集成器返回假就不再看后面的元素，收尾仍然执行。
 */
public class GathererWindow {
    static final class Window {
        final int[] buf;
        int filled;

        Window(int size) {
            this.buf = new int[size];
        }

        String push(int value) {
            buf[filled] = value;
            filled++;
            if (filled < buf.length) {
                return "";
            }
            String emitted = join(buf.length);
            filled = 0;
            return emitted;
        }

        String finish() {
            if (filled == 0) {
                return "";
            }
            String emitted = join(filled);
            filled = 0;
            return emitted;
        }

        String join(int count) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(',');
                }
                builder.append(buf[i]);
            }
            return builder.toString();
        }
    }

    public static void main(String[] args) {
        int[] data = {1, 2, 3, 4, 5};
        Window window = new Window(2);
        System.out.println("场景1 窗口凑满才交出");
        System.out.println("窗口=2");
        for (int value : data) {
            String emitted = window.push(value);
            if (emitted.length() > 0) {
                System.out.println("交出=" + emitted);
            }
        }
        System.out.println("收尾交出=" + window.finish());

        Window partial = new Window(2);
        int[] more = {1, 2, 3};
        System.out.println("场景2 集成器返回假就停");
        for (int value : more) {
            if (value >= 2) {
                System.out.println("集成器返回假");
                System.out.println("没看到=" + value);
                break;
            }
            System.out.println("看到=" + value);
            partial.push(value);
        }
        System.out.println("收尾执行=true");
        System.out.println("收尾交出=" + partial.finish());
    }
}
