package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import icu.lyt0628.qs.model.performance.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;
import java.util.UUID;

/**
 * 除了实体以外，我还需要让客户端的相机控制器停止行动，与其重写逻辑，
 * 不如把相机也当作实体进行控制，因为有时候我们需要直接设置相机的位置, 以及停止原本相机控制器的控制
 *
 * 服务器还没有做寻路，团体的多个ai不太好办，先单个ai，单个ai打.
 *
 * 现在剧情里没有理由打怪，就随便把打怪的活动插进故事点中
 */
@SpringBootTest
class PerformanceServiceImplTest {

    @Autowired
    private PerformanceService performanceService;

    /**
     * 常用表演模板,在指定虚拟相机下执行某段对话
     */
    @Test
    void test(){
        // 表演1, 实例化表演实例化虚拟相机,虚拟相机表演子级瞄准玩家, timeline 子表演 设置相机位置
        InstantiationPerformance instantiationPerf = new InstantiationPerformance();
        instantiationPerf.setPrefab("vc_0001");
        instantiationPerf.setAutoDestroy(true);
        instantiationPerf.setPos(new Vector3(1, 1, 1));
        instantiationPerf.setInitEnable(true);
        instantiationPerf.setDuration(0);
        instantiationPerf.setRot(new Quaternion(0, 0, 0, 1));
        instantiationPerf.setPosition(PerformancePosition.START);
        instantiationPerf.setOffset(0);
        instantiationPerf.setWrapContent(true);

        CinemachinePerformance cinemachinePerformance = new CinemachinePerformance();
        cinemachinePerformance.getContextBindings().add(new ContextBinding("virtual-camera"));
        cinemachinePerformance.getEntityBindings().add(new EntityBinding("lyt0628", "lyt0628"));
        cinemachinePerformance.setVirtualCamera("virtual-camera");
        cinemachinePerformance.setFollow("lyt0628");
        cinemachinePerformance.setLookAt("lyt0628");
        cinemachinePerformance.setPosition(PerformancePosition.START);
        cinemachinePerformance.setOffset(0);
        cinemachinePerformance.setWrapContent(true);


        UnityTimelinePerformance timelinePerformance = new UnityTimelinePerformance();
        timelinePerformance.setTimeline("tl_a1c1e1_0001");
        timelinePerformance.getContextBindings().add(new ContextBinding("virtrual-camera"));



        cinemachinePerformance.setParentId("mount-point-perf");
        timelinePerformance.setParentId("68c948fa05fd284379e86008");


//        StepVerifier.create(performanceService.createPerformanceFlat(instantiationPerf).then())
//                .verifyComplete();

//        StepVerifier.create(performanceService.createPerformanceFlat(cinemachinePerformance).then())
//                .verifyComplete();
//
//        StepVerifier.create(performanceService.createPerformanceFlat(timelinePerformance).then())
//                .verifyComplete();

    }

    @Test
    void createPerformanceFlat() {
        // PAN 镜头展示完菲利斯后，展示菲利斯的独白，菲利斯对自己角和尾巴的惊慌
        // PAN 镜头是 实例化表演，cinemachine表演(TODO 没有做数据的绑定，因此这个层级可忽略)，和timeline 表演的组合，
        // 菲利斯的独白是 几个对话表演的接连切换，每个对话表演都持有一个cinemachine/或者简单实例化的cinemachine 的子表演用来控制镜头

        // 米莉亚登场后，要显示菲利斯对米莉亚评价感受的独白
        // 那就是传说中的黄金公主吗，好强大的气场
        // 居然由米莉亚公主亲自授课，太幸运了
        StepVerifier.create(performanceService.createPerformance(PerformanceType.ENTITY_ANIMATION_CLIP).then())
                .verifyComplete();



//        var perf = new DialogPerformance();
//        perf.setType(PerformanceType.DIALOG);
//        perf.setId("perf-001");
//        perf.setDialogId("002458");
//        performanceService.createPerformance(perf)
//                .subscribe();

//        UnityTimelinePerformance perf = new UnityTimelinePerformance();
//        perf.setId("tl-a1c1e1_Ruby_Daemon_divatation");
//        perf.setTimelineId("a1c1e1_Ruby_Daemon_divatation");
////        perf.setType(PerformanceType.UNITY_TIMELINE);
//        StepVerifier.create(performanceService.createPerformance(perf))
//                .expectNextMatches(p->
//                        Objects.equals(p.getId(), perf.getId()))
//                .verifyComplete();


        // 外层使用 Dialog 表演

        // 内层使用简单 Cinemachine 表演控制相机视角，不跟随，固定机位，固定 lookAt
        // lookAt 使用实体绑定
        // TODO 通过信号定位，在对话中定位正反打相机
        // TODO Cinemachine 的表演应该有多种，每种都是具体的设置
        // 比如说信号定位的简单相机切换
        // 尤其是设计到 多个机位的表现

        // TODO  为常用表演的创建添加 Facade 方法

    }

    @Test
    void createVFXPerformance() {
        StepVerifier.create(performanceService.setTimelineAsset("689f33e12f87f26c214a72f0", "tl_a1c1e1_Ruby_Daemon_divatation"))
                .expectNextMatches(p-> Objects.equals(p.getTimeline(), "tl_a1c1e1_Ruby_Daemon_divatation"))
                .verifyComplete();
    }

    @Test
    void createPerformanceFlatDeep() {
//        StepVerifier.create(performanceService.createPerformance(PerformanceType.DIALOG))
//                .expectNextMatches(p->p.getId() != null)
//                .verifyComplete();
//        InstantiationPerformance instantiationPerf = new InstantiationPerformance();
//        instantiationPerf.setPrefab("Player_Samurai");
//        instantiationPerf.setAutoDestroy(true);
//        instantiationPerf.setPos(new Vector3(1, 1, 1));
//        instantiationPerf.setInitEnable(true);
//        instantiationPerf.setDuration(0);
//        instantiationPerf.setRotation(new Vector3(0, 0, 0));
//        instantiationPerf.setPosition(PerformancePosition.START);
//        instantiationPerf.setOffset(0);
//        instantiationPerf.setWrapContent(true);
//
//        // 从上下文获取的方式，表演id是数据库生成的，应当由其他结构数据来适应表演id才行
//        UnityTimelinePerformance timelinePerformance = new UnityTimelinePerformance();
//        timelinePerformance.setId(UUID.randomUUID().toString());
//        timelinePerformance.setTimeline("tl_a1c1e1_Ruby_Daemon_divatation");
//
//        instantiationPerf.getChildren().add(timelinePerformance);
//
//
//        StepVerifier.create(performanceService
//                        .createPerformance(instantiationPerf))
//                .expectNextMatches(p->p.getId() != null)
//                .verifyComplete();

//        StepVerifier.create(performanceService
//                        .createPerformanceFlat(PerformanceType.UNITY_TIMELINE))
//                .expectNextMatches(p->p.getId() != null)
//                .verifyComplete();

    }
//tl_a1c1e1_Ruby_Daemon_divatation
    @Test
    void deletePerformance() {
        DialogPerformance dialogPerformance = new DialogPerformance();
        dialogPerformance.setDialogId("002458");
        CinemachinePerformance cinemachinePerformance = new CinemachinePerformance();
        cinemachinePerformance.setId(UUID.randomUUID().toString());
        cinemachinePerformance.setVirtualCamera("vc_0001");
        cinemachinePerformance.setFillParent(true);
        dialogPerformance.getChildren().add(cinemachinePerformance);

        StepVerifier.create(performanceService
                        .createPerformance(dialogPerformance))
                .expectNextMatches(p->p.getId() != null)
                .verifyComplete();
    }

    @Test
    void findAllPerformances() {
        InstantiationPerformance vcam = new InstantiationPerformance();
        vcam.setPrefab("vc_0001");
        vcam.setAutoDestroy(true);
        vcam.setWrapContent(true);

        InstantiationPerformance vcam2 = new InstantiationPerformance();
        vcam2.setPrefab("vc_0001");
        vcam2.setAutoDestroy(true);
        vcam2.setWrapContent(true);

        UnityTimelinePerformance timeline = new UnityTimelinePerformance();
//        timeline.getContextBindings().add() 上面两个表演
        timeline.setTimeline("tl_a1c1e1_0002");
        timeline.getEntityBindings().add(new EntityBinding("phyllis_001", Constants.PLAYER_ENTITY_ID));
        timeline.getEntityBindings().add(new EntityBinding("shaista_001", "shaista_a1c1e1_001"));


        vcam.getChildren().add(vcam2);
        vcam2.getChildren().add(timeline);

        StepVerifier.create(performanceService.createPerformanceFlat(vcam))
                .expectNext(vcam, vcam2, timeline)
                .verifyComplete();

    }

    /**
     * 菲利斯的静止镜头。
     * 对话系的简单表演.
     * 层级是
     * - 实例化表演用于产生虚拟相机
     * -- 虚拟相机表演绑定上面的相机
     * --- dialog 表演 进行对话
     *
     * 层次化的表演更好组织，但是脚本化修改比较麻烦.
     * 我比较倾向于使用平坦的表演
     */
    @Test
    void findPerformanceDeep() {
        StepVerifier.create(performanceService.createPerformance(PerformanceType.DIALOG))
                .expectNext()
                .verifyComplete();
    }

    @Test
    void getPerformanceById() {
        StepVerifier.create(performanceService.createPerformanceFlat("68cbf933fc1c806e8f16b130", PerformanceType.INSTANTIATION).then())
                .verifyComplete();
    }

    @Test
    void setDialog() {
        StepVerifier.create(performanceService
                        .setDialog("689f1f815c27de7f1cc843ae", "002458"))
                .expectNextMatches(p-> Objects.equals(p.getDialogId(), "002458"))
                .verifyComplete();

        /// 对话表演中，嵌套一个 fillParent 的虚拟相机表演
    }

    // 除了骨骼的个数外，骨骼的方向也需要约定好
    @Test
    void setAnimationClip() {
    }

    @Test
    void addClipAnimationTransition() {
    }

    @Test
    void removeClipAnimationTransition() {
    }

    @Test
    void editPerformance() {
        // 实例化表演，wrapContent = true.

        // Timeline 表演
    }

    @Test
    void setInstantiationPrefab() {
        StepVerifier.create(performanceService.setInstantiationPrefab("689f23bd6f345a64ba50a1dd", "prefab/particle/slash_001"))
                .expectNextMatches(p->p.getId() != null
                && Objects.equals(p.getPrefab(), "prefab/particle/slash_001"))
                .verifyComplete();
    }
}