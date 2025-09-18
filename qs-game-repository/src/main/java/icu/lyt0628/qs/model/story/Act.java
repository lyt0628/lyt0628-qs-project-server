package icu.lyt0628.qs.model.story;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 幕，三层故事结构的最上层，由一系列章节组成。用来组织主线故事。
 * 幕由多个章节组成，每个章节
 *
 * 只是章节的简单聚合，用来细分数据层次的，本身没有多大含义
 * 如果有需要跨 Chapter 的剧情设计出现，就需要有独立的根来索引故事
 * 一幕完成，的条件是幕中的所有章节线性遍历完成了
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class Act extends PersistStoryLayer{
    @Id
    private String id;
    private Map<String, String> chapterMap = new HashMap<>();

    @Transient
    private transient List<Chapter> chapters = new ArrayList<>();
}