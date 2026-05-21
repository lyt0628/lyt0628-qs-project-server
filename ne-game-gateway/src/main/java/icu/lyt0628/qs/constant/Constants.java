package icu.lyt0628.qs.constant;

public class Constants {
    public final static String CLIENT_STATE_MACHINE_NAME = "CLIENT_STATE_MACHINE_NAME";
    public final  static String CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CHANNEL_CONTEXT = "CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CHANNEL_CONTEXT";
    public final static String CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CLIENT_ENTRY = "CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CLIENT_ENTRY";


    /**
     * SIMD 加速计算可能产生的浮点误差，
     * 小于这个误差就可以近似地认为 0
     */
    public static final float SIMD_EPSILON = 1.19209290e-07f;

}
