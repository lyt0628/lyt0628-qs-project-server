package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.dto.ActDto;
import icu.lyt0628.qs.api.dto.ActReqDto;
import icu.lyt0628.qs.api.dto.ChapterGraphDto;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.api.util.DtoUtils;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.CS_ActResp;
import icu.lyt0628.qs.proto.msg.v1.ChapterGraph;
import icu.lyt0628.qs.service.ActService;
import icu.lyt0628.qs.service.ChapterService;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Map;

@Controller
public class ActRequestHandler implements RequestHandler<ActReqDto, ActDto> {
    // 简单资源数据获取直接点，复杂再改到 service 中
    private final ActService actService;
    private final ChapterService chapterService;

    public ActRequestHandler(ActService actService, ChapterService chapterService) {
        this.actService = actService;
        this.chapterService = chapterService;
    }



    @Override
    public Mono<ActDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        ActReqDto data = (ActReqDto) domain;
        String actId = data.getActId();

        return actService.getById(actId)
                .flatMap(act -> {
                    Map<String, String> graphs = act.getChapterMap();
                    ArrayList<ChapterGraphDto> eventGraphs = new ArrayList<>();
                    return Flux.fromIterable(graphs.entrySet())
                            .flatMap(pair->{
                                String graphId = pair.getKey();
                                String rootId = pair.getValue();

                                return chapterService.getEdgesBySourceId(rootId)
                                        .collectList()
                                        .doOnNext(edges-> eventGraphs.add(new ChapterGraphDto(graphId, rootId, edges)));
                            }).then(Mono.just(new ActDto(eventGraphs)));
                });
    }



    private static final ActRequestMessageConvertor convertor = new ActRequestMessageConvertor();
    @Override
    public GameMessageConvertor<ActReqDto, ActDto> getConvertor() {
        return convertor;
    }

    private static class ActRequestMessageConvertor implements GameMessageConvertor<ActReqDto, ActDto>
    {

        @Override
        public ActReqDto convert(GameReq gameReq) {
            return new ActReqDto(gameReq.getReference());
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
            ActDto data = (ActDto) domain;
            builder.setCsActResp(CS_ActResp.newBuilder()
                            .addAllChapterGraphs(data.getChapterGraphs().stream().map(g->ChapterGraph.newBuilder()
                                    .setId(g.getId())
                                    .setRoot(g.getRoot())
                                    .addAllEdges(g.getEdges().stream().map(DtoUtils::convert).toList())
                                    .build()).toList())
                    .build());
            return builder;
        }
    }
}
