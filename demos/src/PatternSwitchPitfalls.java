package mapdemo;

/**
 * 对 switch 的模式匹配在 JDK 21 才成为正式语法。JDK 17 需要预览参数。
 * 这里不打开预览，只用分支把三件已经定下来的规则印出来：
 * null 不会走进类型分支；父类型写在前面会挡住子类型；
 * default 让新增的许可类型不再变成编译错误。
 */
public class PatternSwitchPitfalls {
    static String withoutNull(String kind) {
        if (kind == null) {
            return "失败 空指针";
        }
        if ("Circle".equals(kind)) {
            return "Circle";
        }
        return "其他";
    }

    static String withNull(String kind) {
        if (kind == null) {
            return "null";
        }
        if ("Circle".equals(kind)) {
            return "Circle";
        }
        return "其他";
    }

    static String order(boolean parentFirst) {
        if (parentFirst) {
            return "编译失败 被挡住";
        }
        return "走到 Circle";
    }

    static String addedType(boolean hasDefault) {
        if (hasDefault) {
            return "走到 default";
        }
        return "编译失败 未覆盖";
    }

    public static void main(String[] args) {
        System.out.println("场景1 null 不会走进类型分支");
        System.out.println("选择器 null 没有 case null: " + withoutNull(null));
        System.out.println("选择器 null 有 case null: 走到 " + withNull(null));
        System.out.println("选择器 Circle: 走到 " + withNull("Circle"));

        System.out.println("场景2 父类型在前会挡住子类型");
        System.out.println("父类型在前 子类型在后: " + order(true));
        System.out.println("子类型在前 父类型在后: " + order(false));

        System.out.println("场景3 default 会吞掉新类型");
        System.out.println("没有 default 时新增 Triangle: " + addedType(false));
        System.out.println("有 default 时新增 Triangle: " + addedType(true));
        boolean guardCovers = false;
        System.out.println("when 守卫不算覆盖: 未穷尽=" + !guardCovers);
    }
}
