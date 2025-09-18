package icu.lyt0628.api;

import icu.lyt0628.common.Constants;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(Constants.API_BASE)
public class LoginController {
    @GetMapping("/login")
    public Mono<String> login()
    {
        return Mono.just("123");
    }
}
