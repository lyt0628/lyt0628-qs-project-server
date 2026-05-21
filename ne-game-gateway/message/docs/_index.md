
消息大概这么划分
请求(Request)-响应(Response)
动作(Action)-同步(Sync)
通知（Notification）

Req 和 Resp/Sync 后缀用于标明消息的方向 
Req, 表示客户端到服务端。Resp/Sync 表示服务端到客户端

如果消息是方法行动的同步，就加上 Action

行动的命令就直接 类型名+方法名+Action 命令就好。
命令规范一点，文件层次就能少一点