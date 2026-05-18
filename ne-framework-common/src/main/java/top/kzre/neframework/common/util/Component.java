//package top.kzre.neframework.common.util;
//
//import lombok.Getter;
//import lombok.Setter;
//
//@Getter
//public class Component {
//
//    @Setter
//    private Entity entity;
//    private boolean active = true;
//
//
//    public void onStart() {
//
//    }
//
//
//    public void onEnable() {
//
//    }
//
//
//    public void onDisable() {
//
//    }
//
//
//    public void onDestroy() {
//
//    }
//
//     void setActive(boolean b) {
//        if(active == b){
//            return;
//        }
//        active = b;
//
//        Entity e = getEntity();
//        if(e == null){
//            return;
//        }
//
//        if(b) { // 如果设置为启动
//            if(e.started() && e.enabled()){ //可运行就立即启动
//                onEnable();
//            }
//        }else { // 如果设置为禁用
//            if(e.started() && e.enabled()){ // 在运行就直接禁用
//                onDisable();
//            }
//        }
//    }
//}
