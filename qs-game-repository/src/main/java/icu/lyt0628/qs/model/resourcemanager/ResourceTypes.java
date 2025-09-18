package icu.lyt0628.qs.model.resourcemanager;

public class ResourceTypes {

    /**
     * 因为 raw 图片文件本身缺乏元信息，因此每个可用的图片规格都得作为资源类型看待
     */
    public static final String TERRAIN_HEIGHT_MAP_RAW16_PC_513x513 = "TERRAIN_HEIGHT_MAP_RAW16_PC_513x513";
    /**
     * 模型文件，OBJ FBX 之类详细格式容易区分，由程序的自行判断
     */
    public static final String FBX = "MODEL";
}
