package com.pet;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 宠物领养管理系统 - 主启动类
 *
 * <p>该类是 Spring Boot 应用的入口类，负责启动整个应用程序。</p>
 *
 * <p>注解说明：</p>
 * <ul>
 *   <li>{@code @SpringBootApplication} - 组合注解，包含自动配置、组件扫描和配置类声明</li>
 *   <li>{@code @MapperScan} - 自动扫描指定包下的 MyBatis Mapper 接口并注册为 Spring Bean</li>
 * </ul>
 *
 * @author pet
 */
@SpringBootApplication
@MapperScan("com.pet.mapper")
public class PetAdoptionApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(PetAdoptionApplication.class, args);
        System.out.println("========================================");
        System.out.println("  宠物领养管理系统启动成功！");
        System.out.println("  访问地址：http://localhost:8083");
        System.out.println("========================================");
    }
}
