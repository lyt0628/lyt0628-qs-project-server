package top.kzre.negame.gateway.auth.model;

import lombok.Data;

@Data
public class LogupData {
    private String username;    // 登录名（过渡期使用）

    private String password;    // 明文密码
}