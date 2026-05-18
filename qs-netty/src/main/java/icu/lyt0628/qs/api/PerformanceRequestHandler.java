//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.PerformanceReq;
//import icu.lyt0628.qs.api.dto.PerformanceResp;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.PerformanceService;
//import icu.lyt0628.qs.model.performance.*;
//import icu.lyt0628.qs.model.performance.PerformanceType;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.v1.*;
//import icu.lyt0628.qs.proto.model.v1.ContextBinding;
//import icu.lyt0628.qs.proto.model.v1.Performance;
//import icu.lyt0628.qs.proto.model.v1.PerformancePosition;
//import icu.lyt0628.qs.proto.msg.v1.CS_PerformanceResp;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.NotImplementedException;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.logging.log4j.util.Strings;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//
///// TODO 对话的时候固定相机视角
//@Slf4j
//@Controller
//public class PerformanceRequestHandler implements RequestHandler<PerformanceReq, PerformanceResp> {
//   private final PerformanceService performanceService;
//
//    public PerformanceRequestHandler(PerformanceService performanceService) {
//        this.performanceService = performanceService;
//    }
//
//    @Override
//    public Mono<PerformanceResp> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        PerformanceReq req = (PerformanceReq) domain;
//        return Flux.just(req.id())
//                .flatMap(performanceService::getPerformanceTree)
//                .collectList()
//                .map(PerformanceResp::new);
//    }
//
//    private static final GameMessageConvertor<PerformanceReq, PerformanceResp> convertor = new PerformanceMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<PerformanceReq, PerformanceResp> getConvertor() {
//        return convertor;
//    }
//
//
//    private static final class PerformanceMessageConvertor
//            implements GameMessageConvertor<PerformanceReq, PerformanceResp>
//    {
//
//        @Override
//        public PerformanceReq convert(GameReq gameReq) {
//            String perfId = gameReq.getReference();
//            return new PerformanceReq(perfId);
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            PerformanceResp resp = (PerformanceResp) domain;
//            var performances = resp.performances();
//            var perfs = performances.stream().map(perf-> {
//                var perfBuilder = Performance.newBuilder()
//                        .setId(perf.getId())
//                        .setPerformanceType(convert(perf.getType()))
//                        .setPerformancePosition(convert(perf.getPosition()))
//                        .setOffset(perf.getOffset())
//                        .setFillParent(perf.isFillParent())
//                        .setWrapContent(perf.isWrapContent());
//                if(perf.getParentId()!=null){
//                    perfBuilder.setParentId(perf.getParentId());
//                }
//
//                switch (perf.getType()) {
//                    case DIALOG -> {
//                        DialogPerformance data = (DialogPerformance) perf;
//                        perfBuilder.setDialogData(DialogPerformanceData.newBuilder()
//                                        .setDialogId(data.getDialogId())
//                                .build());
//                    }
//                    case ENTITY_ANIMATION_CLIP -> {
//                        EntityAnimationClipPerformance data = (EntityAnimationClipPerformance) perf;
//                        perfBuilder.setEntityAnimationClipPerfData(EntityAnimationClipPerformanceData.newBuilder()
//                                .setEntityId(data.getEntityId())
//                                .setPerformance(data.getPerf())
//                                .build());
//                    }
//                    case INSTANTIATION -> {
//                        InstantiationPerformance data = (InstantiationPerformance) perf;
//                        var dataBuilder = MountPointInstantiationPerformanceData.newBuilder()
//                                .setPrefab(data.getPrefab())
//                                .setAutoDestroy(data.isAutoDestroy())
//                                .setDestroyDelay(data.getDuration())
//                                .setPosition(DtoUtils.convert(data.getPos()))
//                                .setRotation(DtoUtils.convert(data.getRot()))
//                                .setInstantiateInWorld(data.isInstantiateInWorld())
//                                .setInitEnable(data.isInitEnable());
//                        if(StringUtils.isNotBlank(data.getMountPoint())){
//                            data.setMountPoint(data.getMountPoint());
//                        }
//                        perfBuilder.setMountInstantiationData(dataBuilder.build());
//                    }
//                    case UNITY_TIMELINE -> {
//                        UnityTimelinePerformance data = (UnityTimelinePerformance) perf;
//                        perfBuilder.setTimelineData(TimelinePerformanceData.newBuilder()
//                                        .setTimelineAsset(data.getTimeline())
//                                        .addAllEntityBindings(data.getEntityBindings().stream().map(PerformanceMessageConvertor::convert).toList())
//                                        .addAllContextBindings(data.getContextBindings().stream().map(PerformanceMessageConvertor::convert).toList())
//                                .build());
//                    }
//                    case CINEMACHINE -> {
//                        CinemachinePerformance data = (CinemachinePerformance) perf;
//
//                        CinemachinePerformanceData.Builder dataBuilder = CinemachinePerformanceData.newBuilder()
//                                .setVirtualCamera(data.getVirtualCamera())
//                                .setDuration(data.getDuration())
//                                .addAllEntityBindings(data.getEntityBindings().stream().map(PerformanceMessageConvertor::convert).toList())
//                                .addAllContextBindings(data.getContextBindings().stream().map(PerformanceMessageConvertor::convert).toList());
//
//                        if(StringUtils.isNotBlank(data.getFollow())){
//                            dataBuilder.setFollow(data.getFollow());
//                        }
//                        if(StringUtils.isNotBlank(data.getLookAt())){
//                            dataBuilder.setLookAt(data.getLookAt());
//                        }
//
//                        perfBuilder.setCinemachinePerfData(dataBuilder.build());
//                    }
//                    case TEXT -> {
//                        TextPerformance data = (TextPerformance) perf;
//                        perfBuilder.setTextPerfData(TextPerformanceData.newBuilder()
//                                        .setText(data.getText())
//                                .build());
//                    }
//                    case null, default -> {
//                        throw new NotImplementedException();
//                    }
//                }
//
//                return perfBuilder.build();
//            }).toList();
//            var perfBuilder = CS_PerformanceResp.newBuilder();
//
//            perfBuilder.addAllPerformances(perfs);
//            var perfResp = perfBuilder.build();
//            builder.setCsPerformanceResp(perfResp);
//            return builder;
//        }
//
//        private static icu.lyt0628.qs.proto.model.v1.PerformanceType convert(PerformanceType performanceType){
//            return switch (performanceType) {
//                case UNITY_TIMELINE -> icu.lyt0628.qs.proto.model.v1.PerformanceType.PERFORMANCE_TYPE_TIMELINE;
//                case DIALOG -> icu.lyt0628.qs.proto.model.v1.PerformanceType.PERFORMANCE_TYPE_DIALOG;
//                case INSTANTIATION -> icu.lyt0628.qs.proto.model.v1.PerformanceType.PERFORMANCE_TYPE_INSTANTIATION;
//                case CINEMACHINE -> icu.lyt0628.qs.proto.model.v1.PerformanceType.PERFORMANCE_TYPE_CINEMACHINE;
//                case TEXT -> icu.lyt0628.qs.proto.model.v1.PerformanceType.PERFORMANCE_TYPE_TEXT;
//                case ENTITY_ANIMATION_CLIP -> icu.lyt0628.qs.proto.model.v1.PerformanceType.PERFORMANCE_TYPE_ENTITY_ANIMATION_CLIP;
//                case null, default -> throw new NotImplementedException();
//            };
//        }
//
//        private static PerformancePosition convert(icu.lyt0628.qs.model.performance.PerformancePosition position){
//            if(position == icu.lyt0628.qs.model.performance.PerformancePosition.START){
//                return PerformancePosition.PERFORMANCE_POSITION_START;
//            }else {
//                return PerformancePosition.PERFORMANCE_POSITION_END;
//            }
//        }
//
//        private static icu.lyt0628.qs.proto.model.v1.EntityBinding convert(icu.lyt0628.qs.model.performance.EntityBinding entityBinding){
//            if(entityBinding == null){
//                throw new NullPointerException();
//            }
//            if(Strings.isBlank(entityBinding.getEntityId())){
//                throw new IllegalArgumentException();
//            }
//            if(Strings.isBlank(entityBinding.getId())){
//                throw new IllegalArgumentException();
//            }
//
//            return icu.lyt0628.qs.proto.model.v1.EntityBinding.newBuilder()
//                    .setTrackName(entityBinding.getId())
//                    .setEntityId(entityBinding.getEntityId())
//                    .build();
//        }
//
//        private static ContextBinding convert(icu.lyt0628.qs.model.performance.ContextBinding binding){
//            if(binding == null){
//                throw new NullPointerException();
//            }
//            if(StringUtils.isBlank(binding.getId())){
//                throw new IllegalArgumentException();
//            }
//
//            return ContextBinding.newBuilder()
//                    .setId(binding.getId())
//                    .build();
//        }
//    }
//}
