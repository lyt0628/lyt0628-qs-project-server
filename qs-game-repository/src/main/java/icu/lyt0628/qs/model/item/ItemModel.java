package icu.lyt0628.qs.model.item;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
//@Document 物品按边缘类型存储为文档
public class ItemModel {
    /**
     * 物品种类 id, 我们所有的id 都使用自己生成的id
     */
    @Id
    private String classId;

    /**
     * TODO description 这种 View 的不稳定型数据 放三方机制查找，从核心存储中移出
     */
//    private String description;

    /**
     * UI 图片资源路径
     */
    private String imagePath;
    /**
     * 模型 资源路径 TODO 下移层级
     */
    private String prefabPath;

}
