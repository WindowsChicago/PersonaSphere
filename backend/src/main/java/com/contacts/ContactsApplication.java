package com.contacts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 联系人管理系统 - 主应用入口
 * 计算机专业实习项目
 */
@SpringBootApplication
public class ContactsApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ContactsApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(ContactsApplication.class, args);
    }
}
