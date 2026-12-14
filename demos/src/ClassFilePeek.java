package mapdemo;

/**
 * java.lang.classfile 从 JDK 24 起是正式 API。JDK 17 编译不调用它。
 * 这里只解析 class 文件头的魔数、主版本和次版本，以及常量池计数比条目多一。
 */
public class ClassFilePeek {
    static int u2(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xff) << 8) | (bytes[offset + 1] & 0xff);
    }

    static String magic(byte[] bytes) {
        return String.format("%02X%02X%02X%02X", bytes[0] & 0xff, bytes[1] & 0xff, bytes[2] & 0xff, bytes[3] & 0xff);
    }

    static int languageLevel(int major) {
        return major - 44;
    }

    static String kind(int minor) {
        return minor == 65535 ? "预览" : "正式";
    }

    static boolean accepted(boolean previewEnabled, int minor) {
        if (minor == 65535) {
            return previewEnabled;
        }
        return true;
    }

    public static void main(String[] args) {
        byte[] released = new byte[] {
            (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE,
            0x00, 0x00,
            0x00, 61
        };
        byte[] preview = new byte[] {
            (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE,
            (byte) 0xFF, (byte) 0xFF,
            0x00, 61
        };
        int releasedMinor = u2(released, 4);
        int releasedMajor = u2(released, 6);
        int previewMinor = u2(preview, 4);
        int previewMajor = u2(preview, 6);

        System.out.println("场景1 主版本不能单独判断预览");
        System.out.println("魔数=" + magic(released) + " 主版本=" + releasedMajor + " 次版本=" + releasedMinor
            + " 语言级别=" + languageLevel(releasedMajor) + " 种类=" + kind(releasedMinor));
        System.out.println("魔数=" + magic(preview) + " 主版本=" + previewMajor + " 次版本=" + previewMinor
            + " 语言级别=" + languageLevel(previewMajor) + " 种类=" + kind(previewMinor));
        System.out.println("未开预览时接受预览类=" + accepted(false, previewMinor));
        System.out.println("打开预览时接受预览类=" + accepted(true, previewMinor));

        int entries = 2;
        int count = entries + 1;
        System.out.println("场景2 常量池计数比条目多一");
        System.out.println("计数=" + count + " 条目=" + entries);
        System.out.println("下标 0 留空");
    }
}
