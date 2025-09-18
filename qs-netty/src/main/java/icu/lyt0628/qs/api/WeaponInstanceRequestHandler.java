package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.dto.WeaponInstanceDto;
import icu.lyt0628.qs.api.dto.WeaponInstanceReqDto;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.model.item.v1.WeaponInstance;
import icu.lyt0628.qs.service.WeaponService;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;


/**
 * 武器实例资源
 */
@Controller
public class WeaponInstanceRequestHandler implements RequestHandler<WeaponInstanceReqDto, WeaponInstanceDto> {
    private final WeaponService weaponService;

    public WeaponInstanceRequestHandler(WeaponService weaponService) {
        this.weaponService = weaponService;
    }

    @Override
    public Mono<WeaponInstanceDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        WeaponInstanceReqDto dto = (WeaponInstanceReqDto) domain;
        String weaponId = dto.getWeaponId();
        return weaponService.getWeaponInstance(weaponId)
                .map(weaponInstance -> {
                    WeaponInstanceDto ret = new WeaponInstanceDto();
                    ret.setWeaponId(weaponId);
                    ret.setClassId(weaponInstance.getClassId());

                    return ret;
                });
    }


    private static final WeaponInstanceMessageConvertor convertor = new WeaponInstanceMessageConvertor();
    @Override
    public GameMessageConvertor<WeaponInstanceReqDto, WeaponInstanceDto> getConvertor() {
        return convertor;
    }

    private static class WeaponInstanceMessageConvertor implements GameMessageConvertor<WeaponInstanceReqDto, WeaponInstanceDto>
    {

        @Override
        public WeaponInstanceReqDto convert(GameReq gameReq) {
            WeaponInstanceReqDto dto = new WeaponInstanceReqDto();
            String weaponId = gameReq.getReference();
            dto.setWeaponId(weaponId);
            return dto;
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
            WeaponInstanceDto dto = (WeaponInstanceDto) domain;
            builder.setWeaponInstance(WeaponInstance.newBuilder()
                            .setId(dto.getWeaponId())
                            .setClassId(dto.getClassId())
                    .build());
            return builder;
        }
    }
}
