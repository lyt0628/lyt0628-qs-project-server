package icu.lyt0628.qs;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;

/**
 * 内部管理游戏数据的 web 应用.
 */
@CrossOrigin("*")
@SpringBootApplication
public class QSManageApplication {
    public static void main(String[] args) {
        SpringApplication.run(QSManageApplication.class, args);

    }
}
