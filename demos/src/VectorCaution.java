package mapdemo;

/**
 * 向量 API 仍在孵化模块 jdk.incubator.vector，不是 java.base。
 * JDK 17 编译不调用它。这里把两件事的数字固定下来：
 * 车道数随向量宽度变化；掩码为假的车道保持原值，标量回退也一样。
 */
public class VectorCaution {
    static int lanes(int bits, int elementBits) {
        return bits / elementBits;
    }

    static int[] maskedAdd(int[] left, int[] right, boolean[] mask) {
        int[] out = new int[left.length];
        for (int i = 0; i < left.length; i++) {
            out[i] = mask[i] ? left[i] + right[i] : left[i];
        }
        return out;
    }

    public static void main(String[] args) {
        int[] data = {1, 2, 3, 4, 5, 6, 7, 8};
        int sum = 0;
        for (int value : data) {
            sum += value;
        }
        System.out.println("场景1 向量宽度会改变车道数");
        System.out.println("128 位 int 车道=" + lanes(128, 32));
        System.out.println("256 位 int 车道=" + lanes(256, 32));
        System.out.println("同一份 8 个 int 在 128 位要 " + (data.length / lanes(128, 32)) + " 段，在 256 位要 " + (data.length / lanes(256, 32)) + " 段");
        System.out.println("车道加总=" + sum);

        int[] left = {1, 2, 3, 4};
        int[] right = {10, 10, 10, 10};
        boolean[] mask = {true, false, true, false};
        int[] added = maskedAdd(left, right, mask);
        System.out.println("场景2 掩码为假的车道保持原值");
        System.out.println("结果=" + added[0] + "," + added[1] + "," + added[2] + "," + added[3]);
        System.out.println("标量回退也要遵守掩码");
    }
}
