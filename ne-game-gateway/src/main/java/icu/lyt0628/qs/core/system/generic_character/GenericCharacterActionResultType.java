package icu.lyt0628.qs.core.system.generic_character;

public enum GenericCharacterActionResultType {
    /**
     * 未知原因的非法请求
     */
    FAILED,
    /**
     * 给定的参数缺少计算所需的组件
     */
    FAILED_NO_COMPONENT,
    /**
     * 请求通过
     */
    SUCCESS,
}
