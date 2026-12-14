package mapdemo;

/**
 * JDK 17 没有 StructuredTaskScope。这里用一个作用域对象，
 * 把失败取消同级、join 时已经没有还在跑的子任务，以及裸任务留在外面，打印成固定顺序。
 */
public class StructuredScope {
    static final class Scope {
        String failure = "";
        int running;
        boolean joined;

        void fork(String name, boolean ok) {
            if (joined) {
                throw new IllegalStateException("join 之后不能再 fork " + name);
            }
            running++;
            System.out.println("fork " + name + " 运行中=" + running);
            if (!failure.isEmpty()) {
                running--;
                System.out.println(name + " 被取消 运行中=" + running);
                return;
            }
            running--;
            if (!ok) {
                failure = name;
                System.out.println(name + " 失败 运行中=" + running);
                return;
            }
            System.out.println(name + " 完成 运行中=" + running);
        }

        void join() {
            if (running != 0) {
                throw new IllegalStateException(String.valueOf(running));
            }
            joined = true;
            if (failure.isEmpty()) {
                System.out.println("join 成功 运行中=" + running);
            } else {
                System.out.println("join 失败于 " + failure + " 运行中=" + running);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("场景1 子任务失败会取消同级");
        Scope failed = new Scope();
        failed.fork("parse", false);
        failed.fork("load", true);
        failed.join();
        boolean rejected = false;
        try {
            failed.fork("late", true);
        } catch (IllegalStateException ex) {
            rejected = true;
        }
        System.out.println("join 之后再 fork 被拒绝: " + rejected);

        System.out.println("场景2 全部成功才从 join 返回");
        Scope done = new Scope();
        done.fork("read", true);
        done.fork("write", true);
        done.join();

        System.out.println("场景3 不加入作用域的任务");
        System.out.println("父任务返回");
        System.out.println("写审计 仍在跑，没有人 join 它");
    }
}
