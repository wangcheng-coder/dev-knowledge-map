package mapdemo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 记录类的 equals 和 hashCode 由组件生成。数组组件用的是引用相等，可变组件被改掉以后哈希会变。
 */
public class RecordEquals {
    record Point(int x, int y) {}

    record Label(String text, int[] codes) {}

    record Bag(List<String> items) {}

    public static void main(String[] args) {
        Point left = new Point(1, 2);
        Point right = new Point(1, 2);
        System.out.println("相同组件 equals=" + left.equals(right) + " 同一对象=" + (left == right));
        System.out.println("相同组件 hash 相等=" + (left.hashCode() == right.hashCode()));

        int[] first = {1, 2};
        int[] second = {1, 2};
        Label original = new Label("a", first);
        System.out.println("数组内容相同 equals=" + original.equals(new Label("a", second))
                + " Arrays.equals=" + Arrays.equals(first, second));
        System.out.println("同一数组引用 equals=" + original.equals(new Label("a", first)));

        List<String> items = new ArrayList<>();
        items.add("x");
        Bag bag = new Bag(items);
        int before = bag.hashCode();
        items.add("y");
        int after = bag.hashCode();
        System.out.println("改列表前 hash=" + before);
        System.out.println("改列表后 hash=" + after + " 变了=" + (before != after));
    }
}
