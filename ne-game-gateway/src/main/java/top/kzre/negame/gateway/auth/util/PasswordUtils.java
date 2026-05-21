package top.kzre.negame.gateway.auth.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {
    // 生成哈希（cost 默认为 10，与 Rails bcrypt 一致）
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // 验证密码
    public static boolean verify(String password, String hashed) {
        return BCrypt.checkpw(password, hashed);
    }
}
