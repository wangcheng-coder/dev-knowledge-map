package mapdemo;

import java.lang.reflect.Modifier;

/**
 * 密封类型的许可列表在编译期是封闭的。non-sealed 会把这个封闭重新打开。
 */
public class SealedExhaustiveness {
    sealed interface Shape permits Circle, Rect, OpenMark {}

    static final class Circle implements Shape {
        final int r;

        Circle(int r) {
            this.r = r;
        }
    }

    static final class Rect implements Shape {
        final int w;
        final int h;

        Rect(int w, int h) {
            this.w = w;
            this.h = h;
        }
    }

    non-sealed interface OpenMark extends Shape {}

    static class Stamp implements OpenMark {
        final String text;

        Stamp(String text) {
            this.text = text;
        }
    }

    static final class ExtraStamp extends Stamp {
        ExtraStamp(String text) {
            super(text);
        }
    }

    static String covered(Shape shape) {
        if (shape instanceof Circle circle) {
            return "圆 r=" + circle.r;
        }
        if (shape instanceof Rect rect) {
            return "矩形 " + rect.w + "x" + rect.h;
        }
        if (shape instanceof Stamp stamp) {
            return stamp.getClass().getSimpleName() + " 走进 Stamp 分支 text=" + stamp.text;
        }
        return "未覆盖 " + shape.getClass().getSimpleName();
    }

    static String missedPermit() {
        Class<?>[] permitted = Shape.class.getPermittedSubclasses();
        String missed = "";
        if (permitted == null) {
            return "none";
        }
        for (Class<?> type : permitted) {
            if (type == Circle.class || type == Rect.class) {
                continue;
            }
            missed = missed.isEmpty() ? type.getSimpleName() : missed + "," + type.getSimpleName();
        }
        return missed.isEmpty() ? "none" : missed;
    }

    public static void main(String[] args) {
        System.out.println("Circle 是 final: " + Modifier.isFinal(Circle.class.getModifiers()));
        System.out.println("OpenMark 仍是 sealed: " + OpenMark.class.isSealed());
        System.out.println("只处理 Circle 和 Rect 时，许可列表里还剩下: " + missedPermit());
        System.out.println(covered(new Circle(3)));
        System.out.println(covered(new Rect(2, 4)));
        System.out.println(covered(new Stamp("ok")));
        System.out.println(covered(new ExtraStamp("extra")));
    }
}
