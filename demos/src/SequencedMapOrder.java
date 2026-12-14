package mapdemo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JDK 17 没有 SequencedMap。JDK 21 起 LinkedHashMap 才有 putFirst 和 reversed。
 * 这里用一份有序映射把三件事固定下来：
 * 已有的键放到开头会挪走原来的位置；
 * 反转视图的 putFirst 写到原映射的末尾；
 * 空映射的第一个条目是空，不抛异常。
 */
public class SequencedMapOrder {
    static final class Order {
        final List<String> keys = new ArrayList<String>();
        final List<String> values = new ArrayList<String>();

        void putLast(String key, String value) {
            remove(key);
            keys.add(key);
            values.add(value);
        }

        void putFirst(String key, String value) {
            remove(key);
            keys.add(0, key);
            values.add(0, value);
        }

        void remove(String key) {
            int at = keys.indexOf(key);
            if (at >= 0) {
                keys.remove(at);
                values.remove(at);
            }
        }

        String text() {
            return join(keys);
        }

        View reversed() {
            return new View(this);
        }

        String firstEntry() {
            if (keys.isEmpty()) {
                return "空";
            }
            return keys.get(0) + "=" + values.get(0);
        }
    }

    /** reversed() 是视图。视图上的 putFirst 落在原映射的末尾。 */
    static final class View {
        private final Order order;

        View(Order order) {
            this.order = order;
        }

        void putFirst(String key, String value) {
            order.putLast(key, value);
        }

        String text() {
            List<String> copy = new ArrayList<String>(order.keys);
            Collections.reverse(copy);
            return join(copy);
        }
    }

    static String join(List<String> items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(items.get(i));
        }
        return builder.toString();
    }

    public static void main(String[] args) {
        Order map = new Order();
        map.putLast("a", "1");
        map.putLast("b", "2");
        System.out.println("场景1 已有的键放到开头会挪位置");
        System.out.println("原顺序 " + map.text());
        map.putFirst("b", "9");
        System.out.println("putFirst b");
        System.out.println("顺序 " + map.text());
        System.out.println("第一个 " + map.firstEntry());

        Order again = new Order();
        again.putLast("a", "1");
        again.putLast("b", "2");
        View view = again.reversed();
        System.out.println("场景2 反转视图的开头写到原映射的末尾");
        System.out.println("原顺序 " + again.text());
        System.out.println("反转视图 " + view.text());
        view.putFirst("c", "3");
        System.out.println("反转视图 putFirst c");
        System.out.println("反转视图 " + view.text());
        System.out.println("原顺序 " + again.text());

        Order empty = new Order();
        System.out.println("场景3 空映射的第一个条目是空");
        System.out.println("firstEntry=" + empty.firstEntry());
    }
}
