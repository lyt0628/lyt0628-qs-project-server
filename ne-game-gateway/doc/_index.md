
# 位置同步

由 icu.lyt0628.qs.domain.util.MoveSyncSender 负责发送位置同步消息。
客户端 消息处理器接受后查找实体，直接同步transform.


# 增加一个实体的步骤

- 添加实体构建的预制体的定义 prefab 文档
- 添加实体的定义 entity 文档
- 根据 实体的 entityType 检查实体的工厂是否实现

# 添加一个实体工厂的步骤