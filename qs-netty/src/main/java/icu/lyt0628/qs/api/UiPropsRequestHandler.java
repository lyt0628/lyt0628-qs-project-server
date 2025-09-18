package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.dto.UiProp;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.repo.PropModelRepo;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 用于 UI 的 道具数据请求
 * TODO i18n 数据放在服务器
 *
 * 先请求玩家仓库 获取物品 id后，
 * 在根据id 请求数据.
 * 因为道具在 MongoDB 是按叶子层级存储的所以查询时候也得按叶子查询
 */
@Controller
public class UiPropsRequestHandler implements RequestHandler<List<String>, List<UiProp>> {
    private final PropModelRepo propRepo;

    public UiPropsRequestHandler(PropModelRepo propRepo) {
        this.propRepo = propRepo;
    }

    @Override
    public Mono<List<UiProp>> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        propRepo.findById("")
                .map(prp->{
                    UiProp uiProp = new UiProp();
                    uiProp.setName(prp.getClassId());
                    // TODO 外部查找的方式获取文本资源
                    return uiProp;
                });
        return null;
    }

    @Override
    public GameMessageConvertor<List<String>, List<UiProp>> getConvertor() {
        return null;
    }
    // 名称，图片，描述
    private static class UiPropsMessageConvertor implements GameMessageConvertor<List<String>, List<UiProp>>
    {

        @Override
        public List<String> convert(GameReq gameReq) {
            return gameReq.getReferencesList();
        }


        @SuppressWarnings("unchecked")
        @Override
        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
            List<UiProp> props = (List<UiProp>) domain;
            for (UiProp prop : props) {
                builder.addUiProps(icu.lyt0628.qs.proto.model.ui.item.v1.UiProp.newBuilder()
                        .setName(prop.getName())
                        .setDescription(prop.getDescription())
                        .setImage(prop.getImage())
                        .build());
            }
            return builder;
        }
    }
}
