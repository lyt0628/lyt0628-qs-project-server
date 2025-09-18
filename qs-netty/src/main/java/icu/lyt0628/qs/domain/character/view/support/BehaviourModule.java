package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.constant.IntCode;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.domain.GameEntity;
import lombok.Getter;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import reactor.core.publisher.Mono;

import java.util.Dictionary;
import java.util.Hashtable;
import java.util.Objects;

/**
 * 行为插件是可以动态插拔的行为,在行为插件执行的时候,其他组件会被直接禁止.
 * 因为其他视图是直接被禁止,因此可实现的效果比较优先,例如,无法为这个状态
 * 下的死亡添加独立动画(虽然可以设置,但是比较麻烦).
 * 大部分的动态内容都以行为插件的形式实现,比如受击反应,
 * 所有细节针对行为插件封装, 可用功能作为基类属性实现.
 * 行为模组是基于 具体类 BehaviourExtensionView 设计的,
 * 已经不适合使用接口了
 * 子类沙盒模式
 */
public abstract class BehaviourModule implements BehaviourModuleSpec{
    protected final GameEntity entity;
    protected final Transform transform;
    protected final KinematicCharacterController characterController;
    protected final StateMachine<String, String> stateMachine;
    protected final BehaviourModuleProvider moduleProvider;
    private final Dictionary<Object, Object> extendedState =new Hashtable<>();

    /**
     * 行为模组是否接管角色控制
     */
    @Getter
    private boolean inControl;


    @Getter
    private boolean enabled;

    protected BehaviourModule(GameEntity entity, Transform transform, KinematicCharacterController characterController, StateMachine<String, String> stateMachine, BehaviourModuleProvider moduleProvider) {
        this.entity = entity;
        this.transform = transform;
        this.characterController = characterController;
        this.stateMachine = stateMachine;
        this.moduleProvider = moduleProvider;
    }
    public void enable(){
        enabled = true;

    }

    public String getEntityId(){
        return entity.getEntityId();
    }

    public void disable(){
        enabled = false;
    }

    // 服务器的行为模组没有外部资源，不需要异步启动

    public void onModuleUpdate(){

    }

    /**
     * 获取当前角色状态的id
     */
    protected String getState(){
        return stateMachine.getState().getId();
    }

    /**
     * 接管角色控制
     * @return 是否成功接管角色控制
     */
    public boolean beginControl(){
        if(inModuleControl()){
            return false;
        }

        stateMachine.sendEvent(Mono.just(MessageBuilder
                .withPayload(BehaviourExtensionView.EVENT_BEHAVIOUR_EXTENSION_BEGIN_CONTROL)
                .build())).subscribe();
        inControl = inModuleControl();
        return inControl;
    }

    private boolean inModuleControl(){
        return Objects.equals(getState(), BehaviourExtensionView.STATE_BEHAVIOUR_EXTENSION);
    }

    @Override
    public void dispose() {
        moduleProvider.release(this);
    }

    /**
     * 结束角色控制
     */
    public void endControl(String targetState){
        if(!inControl){
            return;
        }

        stateMachine.sendEvent(Mono.just(MessageBuilder
                .withPayload(targetState).build()))
                .subscribe();

        inControl = inModuleControl();
        if(inControl){
            throw new RuntimeException();
            // 我们展示忽略异常处理，因为很麻烦，后面再来处理
            // 退出状态不支持异常的处理办法是，不处理，测试阶段直接解决
            // 不过运行时遇到了 catch 后，回滚状态，报告脚本出错
//            throw new BehaviourModuleExitStateNotSupportException();
        }
    }

    @Override
    public int action1() {
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action2() {
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action3() {
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action4() {
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action5() {
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action6() {
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public Dictionary<Object, Object> getExtendedState() {
        return extendedState;
    }

    public void setMoveDirection(float x, float y, float z){
        if(characterController == null){
            return;
        }
        characterController.setMoveDirection(new Vector3Impl(x, y, z));
    }

}
