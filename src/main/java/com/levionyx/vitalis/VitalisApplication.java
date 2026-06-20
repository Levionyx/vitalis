package com.levionyx.vitalis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VitalisApplication {

    public static void main(String[] args) {
        SpringApplication.run(VitalisApplication.class, args);
        System.out.println("健康管理助手服务启动成功~~~");
    }

}
