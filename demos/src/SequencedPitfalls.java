package mapdemo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JDK 17 没有 SequencedCollection。JDK 21 起 List 才有 reversed、addFirst 和 getFirst。
 * 这里用一份名单和它的反转视图把三件事的顺序固定下来：
 * 在反转视图开头插入，写回的是原列表的末尾；
 * 空列表取第一个失败；不可改的列表不能插入。
 */
public class SequencedPitfalls {
    static final class Deck {
        final List<String> items = new ArrayList<String>();

        void addLast(String value) {
            items.add(value);
        }

        View reversed() {
            return new View(this);
        }

        String text() {
            return join(items);
        }
    }

    /** reversed() 返回的是视图。addFirst 落在原列表的末尾。 */
    static final class View {
        private final Deck deck;

        View(Deck deck) {
            this.deck = deck;
        }

        void addFirst(String value) {
            deck.addLast(value);
        }

        String text() {
            List<String> copy = new ArrayList<String>(deck.items);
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

    static void getFirst(List<String> items) {
        if (items.isEmpty()) {
            System.out.println("getFirst 失败 没有元素");
            return;
        }
        System.out.println("getFirst=" + items.get(0));
    }

    static void addFirst(List<String> items, String value) {
        try {
            items.add(0, value);
            System.out.println("addFirst 成功");
        } catch (UnsupportedOperationException ex) {
            System.out.println("addFirst 失败 不支持");
        }
    }

    public static void main(String[] args) {
        Deck deck = new Deck();
        deck.addLast("a");
        deck.addLast("b");
        View reversed = deck.reversed();

        System.out.println("场景1 反转视图会改到原列表");
        System.out.println("原列表 " + deck.text());
        System.out.println("反转视图 " + reversed.text());
        System.out.println("反转视图开头插入 c");
        reversed.addFirst("c");
        System.out.println("反转视图 " + reversed.text());
        System.out.println("原列表 " + deck.text());

        System.out.println("场景2 空列表取第一个");
        getFirst(new ArrayList<String>());

        System.out.println("场景3 不可改列表不能插入");
        List<String> fixed = Collections.unmodifiableList(new ArrayList<String>());
        addFirst(fixed, "b");
    }
}
