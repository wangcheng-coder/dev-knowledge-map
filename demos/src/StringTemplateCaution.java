package mapdemo;

/**
 * 字符串模板在 JDK 21、22 是预览，之后撤回，没有进入正式语言。
 * JDK 17 不能写 STR."..."。这里用片段和值把两件事固定下来：
 * 直接拼接不会转义；处理器看到的是分开的片段和值。
 */
public class StringTemplateCaution {
    static String join(String[] fragments, String[] values) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            builder.append(fragments[i]);
            builder.append(values[i]);
        }
        builder.append(fragments[fragments.length - 1]);
        return builder.toString();
    }

    static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static String joinEscaped(String[] fragments, String[] values) {
        String[] safe = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            safe[i] = escape(values[i]);
        }
        return join(fragments, safe);
    }

    public static void main(String[] args) {
        String[] fragments = new String[] {"用户=", ""};
        String[] values = new String[] {"<script>"};
        System.out.println("场景1 直接拼接不会替你转义");
        System.out.println("片段数=" + fragments.length + " 值数=" + values.length);
        System.out.println("直接拼=" + join(fragments, values));
        System.out.println("转义后=" + joinEscaped(fragments, values));
        System.out.println("场景2 处理器看到的是片段和值");
        System.out.println("值还没拼进片段=true");
        System.out.println("片段0=" + fragments[0]);
        System.out.println("值0=" + values[0]);
    }
}
