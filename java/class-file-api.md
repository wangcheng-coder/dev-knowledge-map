# 类文件 API 只看头部

演示 [ClassFilePeek.java](../demos/src/ClassFilePeek.java)，输出 [ClassFilePeek.txt](../demos/transcripts/ClassFilePeek.txt)。`java.lang.classfile` 从 JDK 24 起是正式 API，JDK 22、23 还是预览。本机编译用的是 JDK 17，所以这个类不调用 `ClassFile`。它用两份写死的文件头把两件事固定下来：主版本相同并不等于都能加载；常量池的计数比真正的条目多一。

字节码指令本身见 [JVM](jvm.md#add-的每一条字节码)。

## 主版本不能单独判断预览

魔数是 `CAFEBABE`。主版本 61 对应语言级别 17，算法是主版本减去 44。次版本 0 是正式类。次版本 65535 是预览类，主版本仍然是 61。

没打开预览的虚拟机拒绝次版本 65535。打开预览才接受。只看主版本会把预览类当成同一级的正式类。

本次运行：

```text
场景1 主版本不能单独判断预览
魔数=CAFEBABE 主版本=61 次版本=0 语言级别=17 种类=正式
魔数=CAFEBABE 主版本=61 次版本=65535 语言级别=17 种类=预览
未开预览时接受预览类=false
打开预览时接受预览类=true
```

类文件 API 的 `ClassFile.parse` 读的也是这几个字段。这里不调用它，避免 JDK 17 上缺少 `java.lang.classfile`。

## 常量池计数比条目多一

常量池的 `constant_pool_count` 比实际条目多 1，因为下标 0 留给虚拟机，不放条目。两条条目的计数是 3。从 0 开始读会把下一条的标签当成一条常量。

```text
场景2 常量池计数比条目多一
计数=3 条目=2
下标 0 留空
```

长常量 `Long` 和 `Double` 还会再占一个空下标。这次演示只有计数这一层。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| 类文件 API | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/classfile` |
| JEP 484 | https://openjdk.org/jeps/484 |
