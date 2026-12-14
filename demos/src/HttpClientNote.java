package mapdemo;

/**
 * JDK 11 起就有 java.net.http.HttpClient。HTTP/2 只是偏好：
 * 明文没有 ALPN，会退回 HTTP/1.1；TLS 上也要对方提供 h2。
 * 一条连接上的某一条流被重置，连接本身还开着。
 * 这里不发网络请求，避免把会变的耗时和地址写进输出。
 */
public class HttpClientNote {
    static String negotiate(String preferred, String transport, boolean peerH2) {
        if (!"HTTP2".equals(preferred) || !"TLS".equals(transport) || !peerH2) {
            return "HTTP1";
        }
        return "HTTP2";
    }

    public static void main(String[] args) {
        System.out.println("场景1 点名 HTTP2 仍可能用上一代");
        System.out.println("偏好=HTTP2 传输=明文 对方有h2 实际="
                + negotiate("HTTP2", "明文", true));
        System.out.println("偏好=HTTP2 传输=TLS 对方有h2 实际="
                + negotiate("HTTP2", "TLS", true));
        System.out.println("偏好=HTTP2 传输=TLS 对方无h2 实际="
                + negotiate("HTTP2", "TLS", false));

        System.out.println("场景2 一条连接上的多条流");
        boolean connectionOpen = true;
        System.out.println("连接数=1 在飞的流=1,3");
        System.out.println("流 1 被重置 连接仍打开=" + connectionOpen);
        System.out.println("流 3 状态=200");
    }
}
