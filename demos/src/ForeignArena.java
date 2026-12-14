package mapdemo;

/**
 * 外部函数与内存 API 到 JDK 22 才是正式 API。JDK 17 只有孵化模块。
 * 这里不用那个模块，把四件事的顺序固定下来：
 * 下标按字节算，越界会失败；受限区域不能给别的线程用；
 * 区域关掉以后不能再读；本地崩溃不会变成 Java 异常。
 */
public class ForeignArena {
    static final class Region {
        private final byte[] bytes;
        private boolean open = true;

        Region(int size) {
            bytes = new byte[size];
        }

        int size() {
            return bytes.length;
        }

        void write(int index, int value) {
            if (!open) {
                System.out.println("写下标 " + index + " 失败 已关闭");
                return;
            }
            if (index < 0 || index >= bytes.length) {
                System.out.println("写下标 " + index + " 失败 越界");
                return;
            }
            bytes[index] = (byte) value;
            System.out.println("写下标 " + index + " 值=" + value);
        }

        void read(String who, int index) {
            if (!"当前线程".equals(who)) {
                System.out.println(who + " 读下标 " + index + " 失败 线程不对");
                return;
            }
            if (!open) {
                System.out.println(who + " 读下标 " + index + " 失败 已关闭");
                return;
            }
            if (index < 0 || index >= bytes.length) {
                System.out.println(who + " 读下标 " + index + " 失败 越界");
                return;
            }
            System.out.println(who + " 读下标 " + index + " =" + (bytes[index] & 0xff));
        }

        void close() {
            open = false;
            System.out.println("关闭区域");
        }
    }

    static void nativeCall(String kind) {
        if ("崩溃".equals(kind)) {
            System.out.println("本地函数崩溃 抛出异常=false 控制权没有回到调用方");
            return;
        }
        System.out.println("本地函数返回 0 抛出异常=false");
    }

    public static void main(String[] args) {
        Region region = new Region(8);
        System.out.println("场景1 区域关闭以后不能再读");
        System.out.println("分配 长度=" + region.size());
        region.write(0, 7);
        region.read("当前线程", 0);
        region.read("当前线程", 8);
        region.read("其他线程", 0);
        region.close();
        region.read("当前线程", 0);

        System.out.println("场景2 本地错误不会变成异常");
        nativeCall("返回");
        nativeCall("崩溃");
    }
}
