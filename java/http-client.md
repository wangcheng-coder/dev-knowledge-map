# HTTP 客户端

演示 [HttpClientNote.java](../demos/src/HttpClientNote.java)，输出 [HttpClientNote.txt](../demos/transcripts/HttpClientNote.txt)。`java.net.http.HttpClient` 从 JDK 11 就能用。`HttpClient.Version.HTTP_2` 表示优先用 HTTP/2，不是保证。谈不下来就用 HTTP/1.1。这个类不发出网络请求，避免把会变的耗时写进输出。TCP 确认号的过程在 [网络](../network/README.md#序号-1000-和-5000-的握手)。

## 点名 HTTP2 仍可能用上一代

HTTP/2 在这条客户端里靠 TLS 握手里的 ALPN 来要 `h2`。明文地址没有这段握手，就算偏好写成 HTTP/2，实际仍是 HTTP/1.1。换成 TLS 之后，对方提供 `h2` 才是 HTTP/2；对方没有，还是 HTTP/1.1。

真正用了哪一版，要看响应上的 `version()`，不要看建客户端时写的偏好。

本次运行：

```text
场景1 点名 HTTP2 仍可能用上一代
偏好=HTTP2 传输=明文 对方有h2 实际=HTTP1
偏好=HTTP2 传输=TLS 对方有h2 实际=HTTP2
偏好=HTTP2 传输=TLS 对方无h2 实际=HTTP1
```

超时只说明应答没在期限内到，不说明对端一定没收到数据。重试必须能识别重复，见 [网络](../network/README.md#拥塞关闭和事件)。

## 一条连接上的多条流

HTTP/2 把多条请求放在同一条连接的不同流上。演示里连接数是 1，同时在飞的是流 1 和流 3。流 1 被重置时连接仍然开着，流 3 还能收到 200。

```text
场景2 一条连接上的多条流
连接数=1 在飞的流=1,3
流 1 被重置 连接仍打开=true
流 3 状态=200
```

取消一条请求，重置的是这条流，不是把整条连接拆掉。连接级的错误才会让上面所有流一起失败。半包仍要应用自己拼，见 [I/O 与网络](io-and-network.md)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `HttpClient` | https://github.com/openjdk/jdk 的 `java.net.http` 中 `java/net/http/HttpClient.java` |
| JEP 110 | https://openjdk.org/jeps/110 |
