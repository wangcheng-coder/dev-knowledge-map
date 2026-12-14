package mapdemo;

import java.util.NoSuchElementException;
import java.util.Optional;

public class OptionalMisuse {
    static int loads;

    static String load() {
        loads++;
        return "loaded";
    }

    public static void main(String[] args) {
        Optional<String> present = Optional.of("ready");
        loads = 0;
        String fromOrElse = present.orElse(load());
        System.out.println("已有值时 orElse(load()) 仍执行 load，次数=" + loads + " 结果=" + fromOrElse);

        loads = 0;
        String fromOrElseGet = present.orElseGet(OptionalMisuse::load);
        System.out.println("已有值时 orElseGet(load) 不执行 load，次数=" + loads + " 结果=" + fromOrElseGet);

        loads = 0;
        String fromEmpty = Optional.<String>empty().orElseGet(OptionalMisuse::load);
        System.out.println("空值时 orElseGet 才执行 load，次数=" + loads + " 结果=" + fromEmpty);

        System.out.println("空 Optional 上 get() 抛出 " + thrownByGet());
        System.out.println("Optional.of(null) 抛出 " + thrownByOfNull());
        System.out.println("ofNullable(null) 是 empty: " + Optional.ofNullable(null).isEmpty());

        Optional<String> mapped = Optional.of("x").map(s -> null);
        System.out.println("map 里返回 null 会变成 empty: " + mapped.isEmpty());

        String fallback = Optional.<String>empty().orElse("anonymous");
        System.out.println("空值用 orElse 得到 " + fallback);
    }

    static String thrownByGet() {
        try {
            Optional.empty().get();
            return "none";
        } catch (NoSuchElementException ex) {
            return ex.getClass().getSimpleName();
        }
    }

    static String thrownByOfNull() {
        try {
            Optional.of(null);
            return "none";
        } catch (NullPointerException ex) {
            return ex.getClass().getSimpleName();
        }
    }
}
