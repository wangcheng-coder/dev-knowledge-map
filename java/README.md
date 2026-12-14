# Java

Java 部分按程序真正执行的顺序写。每一节能在 `demos` 里跑通，并有一份固定下来的输出。

| 顺序 | 页 | 跑这些演示 |
| --- | --- | --- |
| 1 | [语言与类型](language.md) | PassByValue、InitOrder、ClassInitOnce、GenericsErasure、EqualsHashCode、TryWithResources |
| 2 | [密封类](sealed-classes.md) | SealedExhaustiveness |
| 3 | [模式匹配的 switch](pattern-switch.md) | PatternSwitchPitfalls |
| 4 | [记录类](records.md) | RecordEquals |
| 5 | [有序集合](sequenced-collection.md) | SequencedPitfalls |
| 6 | [Optional](optional.md) | OptionalMisuse |
| 7 | [资源关闭](try-with-resources.md) | CloseOrder，并对照 TryWithResources |
| 8 | [JVM](jvm.md) | BytecodeSample、TwoClassLoaders、ClassInitOnce |
| 9 | [并发](concurrency.md) | LostUpdate、ThreadPoolReject |
| 10 | [allOf 的取消](allof-cancel.md) | AllOfCancel |
| 11 | [虚拟线程](virtual-threads.md) | VirtualThreadSchedule |
| 12 | [结构化并发](structured-concurrency.md) | StructuredScope |
| 13 | [作用域值](scoped-values.md) | ScopedBinding |
| 14 | [中断](interrupts.md) | InterruptFlag |
| 15 | [I/O 与网络](io-and-network.md) | BufferIndices、FrameDecoder，并对照 TCP 握手 |
| 16 | [HTTP 客户端](http-client.md) | HttpClientNote |
| 17 | [数据访问](data.md) | IsolationSim、WritePath |
| 18 | [框架](frameworks.md) | ProxySelfInvocation、MiniContainer |
| 19 | [工程化](engineering.md) | 构建和测试的步骤，配合上面任一演示 |
| 20 | [项目索引](projects.md) | 按层跳到外部仓库 |
| 21 | [向量 API](vector-api.md) | VectorCaution |
| 22 | [类文件 API](class-file-api.md) | ClassFilePeek |
| 23 | [有序映射](sequenced-map.md) | SequencedMapOrder |
| 24 | [字符串模板](string-templates.md) | StringTemplateCaution |
| 25 | [收集器](gatherers.md) | GathererWindow |

排障时先对现象：

| 现象 | 打开 |
| --- | --- |
| 参数改了但调用方没变，或对象字段被改了 | [语言与类型](language.md) 的传参 |
| 构造器里读到 null | [语言与类型](language.md) 的初始化 |
| 新增许可类型后分支没跟上，或子类从 non-sealed 下面长出来 | [密封类](sealed-classes.md) |
| null 掉进类型分支，或 default 把新的许可类型吃掉 | [模式匹配的 switch](pattern-switch.md) |
| 两个记录看起来一样但 equals 为 false，或放进 Map 后改了列表就找不到 | [记录类](records.md) |
| 反转视图改了原列表，或空列表取第一个失败 | [有序集合](sequenced-collection.md) |
| 有值时备用计算仍执行，或 `get()` 抛出 NoSuchElementException | [Optional](optional.md) |
| 类找不到、同一份 class 变成两种类型 | [JVM](jvm.md) 的类加载 |
| 计数偏小、任务被拒绝、线程池堆内存 | [并发](concurrency.md) |
| 取消 allOf 之后子任务还在跑，或一个失败后 join 一直不返回 | [allOf 的取消](allof-cancel.md) |
| 套接字在等，别的任务却跑不起来 | [虚拟线程](virtual-threads.md) |
| 子任务失败后同级还在跑，或方法返回以后还有任务在写 | [结构化并发](structured-concurrency.md) |
| 线程池下一任务还读到上一个用户，或这次调用结束以后还能读到绑定 | [作用域值](scoped-values.md) |
| 后打开的资源没有构造完，或关闭异常盖住了业务异常 | [资源关闭](try-with-resources.md) |
| 任务吞掉中断后停不下来 | [中断](interrupts.md) |
| 粘包、半包、Buffer 下标越界 | [I/O 与网络](io-and-network.md) |
| 点名 HTTP/2 却跑成 HTTP/1.1，或取消一条请求把别的流也拆了 | [HTTP 客户端](http-client.md) |
| 向量宽度被写成固定车道数，或掩码为假的车道也被改掉 | [向量 API](vector-api.md) |
| 主版本相同的类被拒绝，或常量池从 0 开始读 | [类文件 API](class-file-api.md) |
| 已有的键再放到开头却还留在原位，或空映射取第一个抛了异常 | [有序映射](sequenced-map.md) |
| 拼接进页面的输入没有转义，或把模板当成已经拼好的字符串 | [字符串模板](string-templates.md) |
| 窗口的最后一段不见了，或集成器返回假以后收尾没跑 | [收集器](gatherers.md) |
| 读到未提交数据、write 返回后掉电丢失 | [数据访问](data.md) |
| 事务注解没有生效、循环依赖 | [框架](frameworks.md) |

运行全部演示：

```bash
bash demos/run.sh
```
