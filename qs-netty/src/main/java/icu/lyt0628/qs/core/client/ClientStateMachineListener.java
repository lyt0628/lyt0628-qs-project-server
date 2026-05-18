package icu.lyt0628.qs.core.client;

import icu.lyt0628.qs.constant.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.statemachine.ExtendedState;
import org.springframework.statemachine.annotation.OnStateChanged;
import org.springframework.statemachine.annotation.OnTransition;
import org.springframework.statemachine.annotation.WithStateMachine;
import top.kzre.neframework.core.Entity;

/**
 * 客户端状态的主控制器
 * TODO：主动触发的，含有外部等待的行为移动到 System
 */
@Slf4j
@WithStateMachine(name = Constants.CLIENT_STATE_MACHINE_NAME)
@Deprecated
public class ClientStateMachineListener {

    private final ApplicationContext context;
    public ClientStateMachineListener(ApplicationContext context){
        this.context = context;
    }

    /**
     * 当客户端成功连接服务器, 我就可以开始订阅它的登录消息了
     */
    @OnTransition
    public void onClientConnected()
    {
        // 确认了是什么客户端
        log.info("Client Connected");
    }

    @OnTransition(source = "HasConnected", target = "HasLogin")
    public void onClientLogin(ExtendedState extendedState)
    {
        Entity cli = (Entity) extendedState.getVariables().get(Constants.CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CLIENT_ENTRY);

        // 确定了是哪个 Player
        // TODO 根据登录信息查询 Player
//        Player player = new Player("lyt0628");
//        PlayerHolder holder = context.getBean(PlayerHolder.class);
//        holder.setPlayer(player);
//        cli.addComponent(holder);
//        log.info("Client Login!!!");


    }

//    @OnTransition(source = "HasLogin", target = "Loading")
//    public void onTryEnterWorld(ExtendedState extendedState)
//    {
//        Entity cli = (Entity) extendedState.getVariables().get(Constants.CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CLIENT_ENTRY);
//
//
//        // 大世界加载任务管理器
//        LoadWorldTaskManagerImpl loadManager;
//        if(!cli.containsComponent(LoadWorldTaskManagerImpl.class)){
//            loadManager = context.getBean(LoadWorldTaskManagerImpl.class);
//            cli.addComponent(loadManager); // 大世界加载进度管理
//        }else {
//            loadManager = cli.getComponent(LoadWorldTaskManagerImpl.class);
//            // enable时候建立订阅, 完成工作的时候就立即销毁了
//            if(!loadManager.isActive()){
//                loadManager.setActive(true);
//            }
//        }
//
//        // 大世界服务 Holder
//        if(!cli.containsComponent(ClientWorldHolderImpl.class)){
//            var worldHolder = context.getBean(ClientWorldHolderImpl.class);
//            cli.addComponent(worldHolder);
//        }else {
//            var worldHolder = cli.getComponent(ClientWorldHolderImpl.class);
//            // worldHolder 在激活的时候创建大世界,disable的时候销毁大世界
//            // 生命周期多少比客户端短
//            if(!worldHolder.isActive()){
//                worldHolder.setActive(true);
//            }
//        }
//
//        /// 游戏世界的实体管理
//        if(!cli.containsComponent(GameEntityManagerImpl.class)){
//            var entryManager = context.getBean(GameEntityManagerImpl.class);
//            cli.addComponent(entryManager); // 服务器的世界实体管理
//        }else {
//            // entryManager 启动时候不做什么事情,
//            // 但是退出的时候关闭所有游戏实体,清空map
//            // 这边写为了对称性
//            var entryManager = cli.getComponent(GameEntityManagerImpl.class);
//            if (!entryManager.isActive()) {
//                entryManager.setActive(true);
//            }
//        }
//
//        // 客户端Spawn的消息负责
//        if(!cli.containsComponent(SpawnServiceImpl.class)){
//            var worldComponent = context.getBean(SpawnServiceImpl.class);
//            cli.addComponent(worldComponent); // 服务器向客户端 Spawn 的消息接口
//        }else {
//            // SpawnService 在 enable的时候创建流, disable 的时候销毁订阅
//            // disable的时候还会对所有 Spawn 发布 Despawn事件(合并为一个Exit事件)
//            var worldComponent = cli.getComponent(SpawnServiceImpl.class);
//            if (!worldComponent.isActive()) {
//                worldComponent.setActive(true);
//            }
//        }
//        // 最后是不要在监听器中变化状态
//        // 在监听中触发状态变化必须设置事件延迟
//        loadManager.initializeWorld().subscribe();
//    }



    @OnStateChanged
    public void onStateChanged()
    {
        log.info("XXXXXXXXXXXXXXXXXXXXXXXXXXX");
    }

    /**
     * 从大世界退出,回到菜单界面.这里要撤销进入大世界时候执行的所有副作用
     */
//    @OnTransition(source = "InWorld", target = "HasLogin")
//    public void onExitWorld(ExtendedState extendedState){
//        Entity cli = (Entity) extendedState.getVariables().get(Constants.CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CLIENT_ENTRY);
//        // 因为外部有立即等待的环境，所以最好不要使用监听器来做业务
//
//        // 需要禁用仅仅在大世界中发挥作用的组件
//        var worldHolder = cli.getComponent(ClientWorldHolderImpl.class);
//        worldHolder.setActive(false);
//        var entityManager = cli.getComponent(GameEntityManagerImpl.class);
//        entityManager.setActive(false);
//        SpawnServiceImpl spawnService = cli.getComponent(SpawnServiceImpl.class);
//        spawnService.setActive(false);
//
//    }

    /**
     * 当意外断线或者是,正常从彩电界面退出
     */
    public void onShutdown(){

    }
}
