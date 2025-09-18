package icu.lyt0628.qs.core.world.components;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@Scope("prototype")
@AllArgsConstructor
public class Transform extends ObjectBehaviourBase {
    // 如果有 RigidBody 组件，那么就从RigidBody 组件拿取数据
    // 否则内部维护自己的位置，仅此

    /// 暴露给包内的Rigid组件
    Vector3 position = new Vector3Impl();
    Quaternion rotation;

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

     public List<Transform> getChildren(List<Transform> children){
         children.addAll(this.children);
         return children;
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
        if(getGameObject().started()){
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().getComponent(RigidBody.class);
                if(body.getTransform() != null){
                    position = body.getTransform().getPosition();
                }

            }
        }
        if(position == null){
            position = Vector3Impl.zero;
        }
        return position;
    }

    public void setPosition(Vector3 position){
        if(getGameObject().started()){
            // 如果启动,就把位置同步到 RigidBody组件
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().getComponent(RigidBody.class);
                if(body.getTransform() != null){
                    icu.lyt0628.physics.api.Transform transform = body.getTransform();
                    icu.lyt0628.physics.api.Transform newTransform = transform.withPosition(position);
                    body.setTransform(newTransform);
                }
            }
        }

        // TODO 递归设置子级

        this.position = position;
    }

    public void setLocalPosition(Vector3 localPosition){
         if(parent == null){
             setPosition(localPosition);
             return;
         }

        Vector3 origin = parent.getPosition();
         this.setPosition(origin.add(localPosition));
    }



    public Quaternion getRotation() {
        // 如果持有RigidBody 组件, 从 RigidBody 获取
        if(getGameObject().started()){
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().getComponent(RigidBody.class);
                if(body.getTransform() != null){
                    rotation = body.getTransform().getRotation();
                }
            }
        }
        if(rotation == null){
            rotation = QuaternionImpl.identity;
        }
        return rotation;
    }

    public void setRotation(Quaternion rotation){
        if(getGameObject().started()){
            if(getGameObject().containsComponent(RigidBody.class)){
                RigidBody body = getGameObject().getComponent(RigidBody.class);
                if(body.getTransform() != null){
                    icu.lyt0628.physics.api.Transform transform = body.getTransform();
                    icu.lyt0628.physics.api.Transform newTransform = transform.withRotation(rotation);
                    body.setTransform(newTransform);
                }
            }
        }
        this.rotation = rotation;
    }

    public void setLocalRotation(Quaternion localRotation){
         if(parent == null){
             setRotation(localRotation);
             return;
         }
         Quaternion basis = parent.getRotation();
         setRotation(localRotation.mul(basis));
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
