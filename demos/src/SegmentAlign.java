package mapdemo;

/**
 * MemorySegment 的对齐检查从 JDK 22 起在 java.lang.foreign。
 * JDK 17 不调用它。这里把两件事的判断固定下来：
 * 偏移必须是布局对齐的倍数；
 * 段自己的最大对齐小于布局时，偏移为 0 也不够。
 */
public class SegmentAlign {
    static boolean canRead(long base, int maxAlign, int layoutAlign, long offset) {
        if (layoutAlign <= 0 || maxAlign <= 0) {
            return false;
        }
        if ((layoutAlign & (layoutAlign - 1)) != 0 || (maxAlign & (maxAlign - 1)) != 0) {
            return false;
        }
        if (layoutAlign > maxAlign) {
            return false;
        }
        if (offset < 0) {
            return false;
        }
        return ((base + offset) & (layoutAlign - 1L)) == 0L;
    }

    public static void main(String[] args) {
        System.out.println("场景1 偏移必须是对齐的倍数");
        System.out.println("基址=16 段对齐=8 布局对齐=8 偏移=0 允许=" + canRead(16, 8, 8, 0));
        System.out.println("基址=16 段对齐=8 布局对齐=8 偏移=4 允许=" + canRead(16, 8, 8, 4));
        System.out.println("基址=16 段对齐=8 布局对齐=8 偏移=8 允许=" + canRead(16, 8, 8, 8));
        System.out.println("场景2 段的最大对齐小于布局时偏移为零也不够");
        System.out.println("基址=16 段对齐=1 布局对齐=8 偏移=0 允许=" + canRead(16, 1, 8, 0));
        System.out.println("原因=段的对齐小于布局");
    }
}
