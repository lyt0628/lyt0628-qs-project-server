package icu.lyt0628.qs.api;


import icu.lyt0628.qs.api.dto.DialogReqDto;
import icu.lyt0628.qs.api.dto.DialogRespDto;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.model.dialog.OptionGuard;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.model.dialog.v1.Dialog;
import icu.lyt0628.qs.proto.model.dialog.v1.DialogNode;
import icu.lyt0628.qs.proto.msg.v1.DialogReq;
import icu.lyt0628.qs.proto.msg.v1.DialogResp;
import icu.lyt0628.qs.service.DialogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;


/**
 * 获取对话数据的Api
 * TODO dialog 数据直接集成到 performance 中，不独立请求
 */
@Slf4j
@Controller
public class DialogRequestHandler
    implements RequestHandler<DialogReqDto, DialogRespDto> {
    private final DialogService dialogService;

    public DialogRequestHandler(DialogService dialogService) {
        this.dialogService = dialogService;
    }

    @Override
    public Mono<DialogRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        DialogReqDto reqDto = (DialogReqDto) domain;
        
        return Mono.just(reqDto.id())
                .flatMap(dialogService::getDialogDeep)
                .map(DialogRespDto::new);
    }

    private static final GameMessageConvertor<DialogReqDto, DialogRespDto> convertor= new DialogMessageConvertor();
    @Override
    public GameMessageConvertor<DialogReqDto, DialogRespDto> getConvertor() {
        return convertor;
    }

    private static final class  DialogMessageConvertor
        implements GameMessageConvertor<DialogReqDto, DialogRespDto>
    {

        @Override
        public DialogReqDto convert(GameReq gameReq) {
            DialogReq dialogReq = gameReq.getDialogReq();

            return new DialogReqDto(dialogReq.getDialogId());
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder gameResp, Object domain) {
            DialogRespDto dialogResp = (DialogRespDto) domain;

            icu.lyt0628.qs.model.dialog.Dialog dialog = dialogResp.dialog();

            Dialog.Builder dialogProtoBuilder = Dialog.newBuilder();
            dialogProtoBuilder.setId(dialog.getRid())
                    .addAllNodes(dialog.getDialogNodes().stream().map(node-> DialogNode.newBuilder()
                            .setId(node.getId())
                            .addAllAdjacentIds(node.getAdjacentNodeIds())
                            .addAllOptionGuards(node.getOptionGuards().stream().map(OptionGuard::getOptionId).toList())
                            .setNpcId(node.getSpeaker())
                            .setContent(node.getContent())
                            .addAllOptions(node.getOptions().stream().map(option-> icu.lyt0628.qs.proto.model.dialog.v1.DialogOption.newBuilder()
                                    .setId(option.getId())
                                    .setText(option.getContent())
                                    .build()).toList()).build()).toList()); // 游戏中用到的id是rid


            Dialog dialogProto = dialogProtoBuilder.build();
            gameResp.setDialogResp(DialogResp.newBuilder()
                            .setDialog(dialogProto)
                    .build());

            return gameResp;
        }
    }
}
