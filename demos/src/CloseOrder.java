package mapdemo;

public class CloseOrder {
    static final class Res implements AutoCloseable {
        final String name;
        final boolean failOpen;
        final boolean failClose;

        Res(String name, boolean failOpen, boolean failClose) {
            this.name = name;
            this.failOpen = failOpen;
            this.failClose = failClose;
            if (failOpen) {
                System.out.println("打开失败 " + name);
                throw new IllegalStateException("打开 " + name + " 失败");
            }
            System.out.println("打开 " + name);
        }

        void work() {
            System.out.println("使用 " + name);
        }

        @Override
        public void close() {
            System.out.println("关闭 " + name);
            if (failClose) {
                throw new IllegalStateException("关闭 " + name + " 失败");
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("场景1 后一个资源打开失败，只关已经打开的");
        try (Res a = new Res("A", false, false); Res b = new Res("B", true, false)) {
            a.work();
        } catch (IllegalStateException ex) {
            System.out.println("主异常: " + ex.getMessage());
            System.out.println("被压制的个数: " + ex.getSuppressed().length);
        }

        System.out.println("场景2 块体成功，关闭失败成为主异常");
        try (Res c = new Res("C", false, true)) {
            c.work();
        } catch (IllegalStateException ex) {
            System.out.println("主异常: " + ex.getMessage());
            System.out.println("被压制的个数: " + ex.getSuppressed().length);
        }

        System.out.println("场景3 null 资源不会被关闭");
        try (Res ignored = null) {
            System.out.println("块体看到资源为 null");
        }
        System.out.println("场景3结束，没有关闭打印");
    }
}
