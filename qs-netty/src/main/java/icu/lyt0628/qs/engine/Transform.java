package icu.lyt0628.qs.engine;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@Scope("prototype")
@AllArgsConstructor
@ToString(exclude = {"parent", "children"})
public class Transform extends ObjectBehaviourBase {
    // 如果有 RigidBody 组件，那么就从RigidBody 组件拿取数据
    // 否则内部维护自己的位置，仅此

    /// TODO 不应该储存 position，现在存着只是因为需要在 启动之前用到
    private Vector3 position;
    private Quaternion rotation;
    private Vector3 scale;

    /**
     * 父对象
     */
    @Getter
    private Transform parent;
    /**
     * 子对象, 包内暴露
     */
     private List<Transform> children = new ArrayList<>();
     void addChild(Transform t){
         children.add(t);
     }

     void removeChild(Transform t){
         children.remove(t);
     }

     public Transform getChild(String name){
         return getChildOptional(name).orElse(null);
     }

     public List<Transform> getChildren(){
         return new ArrayList<>(this.children);
     }

     private Optional<Transform> getChildOptional(String name){
         return children.stream().filter(c -> Objects.equals(c.getGameObject().getName(), name)).findFirst();
     }

    // TODO transform 层级实现
     // 对父层级设置的同时 会递归下降到子层级

    public void setParent(Transform parent){
        if(this.parent != null){
            this.parent.removeChild(this);
        }
        this.parent = parent;
        parent.addChild(this);
    }


    public Transform(){
         position = new Vector3Impl();
         rotation = new QuaternionImpl();
     }


    public Vector3 getPosition(){
        Vector3 position = null;
        if(getGameObject().started()){ // 以物理世界的位置为准
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().requireComponent(RigidBody.class);
                if(body.getTransform() != null){position = body.getTransform().getPosition();
                }
            }
        }
        if(position == null){ // 没能从物理世界获取，就应用设置的数据
            if(parent == null){
                position = this.position;
            }else {
                var origin = parent.getPosition();
                position = origin.add(this.position);
            }
        }
        return position;
    }

    public Vector3 getLocalPosition(){
        return this.position;
    }
    public void setPosition(Vector3 position){
        if(position == null){
            throw new IllegalArgumentException("position");
        }
        if(parent != null){
            var origin = parent.getPosition();
            this.position = position.sub(origin);
        }else{
            this.position = position;
        }

        notifyPositionUpdate(position);
    }

    public void setLocalPosition(Vector3 localPosition){
        if(localPosition == null){
            throw new IllegalArgumentException("localPosition");
        }
        this.position = localPosition;

        // 计算新位置
        Vector3 position;
        if(parent != null){
            Vector3 origin = parent.getPosition();
            position = origin.add(localPosition);
        }else{
            position = localPosition;
        }


        notifyPositionUpdate(position);
    }
    private void notifyPositionUpdate(Vector3 position) {
        // 通知物理世界
        // 如果启动,就把位置同步到 RigidBody组件
        if(getGameObject().started()){
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().requireComponent(RigidBody.class);
                if(body.getTransform() != null){
                    icu.lyt0628.physics.api.Transform transform = body.getTransform();
                    icu.lyt0628.physics.api.Transform newTransform = transform.withPosition(position);
                    body.setTransform(newTransform);
                }
            }
        }

        // 通知子级更新
        if(children != null && !children.isEmpty()){
            for (Transform child : children) {
                child.onPositionUpdate();
            }
        }
    }


    public Quaternion getRotation() {
        Quaternion rotation = null;
        // 如果持有RigidBody 组件, 从 RigidBody 获取
        if(getGameObject().started()){
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().requireComponent(RigidBody.class);
                if(body.getTransform() != null){
                    rotation = body.getTransform().getRotation();
                }
            }
        }
        if(rotation == null){ // 没能从物理世界获取，就应用设置的数据
            if(parent == null){
                rotation = this.rotation;
            }else {
                var face = parent.getRotation();
                rotation = this.rotation.mul(face);
            }
        }
        return rotation;
    }

    public Quaternion getLocalRotation(){
         return this.rotation;
    }

    public void setRotation(Quaternion rotation){
        if(rotation == null){
            throw new IllegalArgumentException("rotation");
        }
        if(parent != null){
            var base = parent.getRotation();
            this.rotation = base.conjugate().mul(rotation);
        }else{
            this.rotation = rotation;
        }

        notifyRotationUpdate(rotation);
    }

    public void setLocalRotation(Quaternion localRotation){
        if(localRotation == null){
            throw new IllegalArgumentException("localRotation");
        }
        this.rotation = localRotation;

        // 计算新位置
        Quaternion rotation;
        if(parent != null){
            Quaternion base = parent.getRotation();
            rotation = localRotation.mul(base);
        }else {
            rotation = localRotation;
        }

        notifyRotationUpdate(rotation);
    }

    private void notifyRotationUpdate(Quaternion rotation) {
        if(getGameObject().started()){
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().requireComponent(RigidBody.class);
                if(body.getTransform() != null){
                    icu.lyt0628.physics.api.Transform transform = body.getTransform();
                    icu.lyt0628.physics.api.Transform newTransform = transform.withRotation(rotation);
                    body.setTransform(newTransform);
                }
            }
        }

        if(children != null && !children.isEmpty()){
            for (Transform child : children) {
                child.onRotationUpdate();
            }
        }
    }


    public void setScale(Vector3 scale){
        if(getGameObject().started()){
            // 如果启动,就把位置同步到 RigidBody组件
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().requireComponent(RigidBody.class);
                if(body.getTransform() != null){
                    icu.lyt0628.physics.api.Transform transform = body.getTransform();
                    icu.lyt0628.physics.api.Transform newTransform = transform.withPosition(position);
                    body.setTransform(newTransform);
                }
            }
        }

        // TODO 递归设置子级

        this.scale = scale;
    }


    public Vector3 getScale(){
        if(getGameObject().started()){
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().requireComponent(RigidBody.class);
                if(body.getTransform() != null){
                    scale = body.getTransform().getScale();
                }

            }
        }
        if(scale == null){
            scale = Vector3Impl.zero;
        }
        return scale;
    }

    /**
     * 通知其，父数据发生改变，来更新自己
     */
    void onPositionUpdate(){
        if(parent == null)return;
        var origin = parent.getPosition();
        var position = origin.add(this.position);
        setPosition(position);
    }

    void onRotationUpdate(){
        if(parent == null)return;
        var base = parent.getRotation();
        var rotation = this.rotation.mul(base);
        setRotation(rotation);
    }




    /**
     * 把向量从本地坐标变换到世界坐标
     */
    public Vector3 transformDirection(Vector3 v){
         Quaternion q = getRotation();
         Quaternion p = new QuaternionImpl(v.getX(), v.getY(), v.getZ(), 0);
         Quaternion rotated = q.mul(p).mul(q.conjugate());
         return new Vector3Impl(rotated.getX(), rotated.getY(), rotated.getZ());
    }

    /**
     * 把向量从世界座标系变换到本地座标系
     */
    public Vector3 inverseTransformDirection(Vector3 v){
        // 获取当前旋转的四元数
        Quaternion q = getRotation();

        // 计算旋转的逆（使用共轭，因为单位四元数的逆等于共轭）
        Quaternion inverseQ = q.conjugate();

        // 将向量转换为四元数形式（实部为0）
        Quaternion p = new QuaternionImpl(v.getX(), v.getY(), v.getZ(), 0);

        // 应用逆旋转：q⁻¹ * v * q
        Quaternion rotated = inverseQ.mul(p).mul(q);

        // 返回旋转后的向量部分
        return new Vector3Impl(rotated.getX(), rotated.getY(), rotated.getZ());
    }


    /**
     * 获取当前物体的前向方向（Z轴正方向）
     * @return 世界坐标系中的前向向量
     */
    public Vector3 forward(){
        // 将本地坐标系的前向向量(0, 0, 1)转换到世界坐标系
        return transformDirection(new Vector3Impl(0, 0, 1));
    }

    /**
     * 获取当前物体的右方向（X轴正方向）
     * @return 世界坐标系中的右向向量
     */
    public Vector3 right(){
        // 将本地坐标系的右向向量(1, 0, 0)转换到世界坐标系
        return transformDirection(new Vector3Impl(1, 0, 0));
    }

    /**
     * 获取当前物体的上方向（Y轴正方向）
     * @return 世界坐标系中的上向向量
     */
    public Vector3 up(){
        // 将本地坐标系的上向向量(0, 1, 0)转换到世界坐标系
        return transformDirection(new Vector3Impl(0, 1, 0));
    }


}
