package org.wse.modelcopilot.controller

import jakarta.annotation.PostConstruct
import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.user.MongoManager

@SpringBootApplication(exclude = [SecurityAutoConfiguration::class])
open class ModelCopilotApp{

    @Bean
    open fun corsConfigurer(): WebMvcConfigurer {
        return object : WebMvcConfigurer {
            override fun addCorsMappings(registry: CorsRegistry) {
                registry.addMapping("/**")
                    .allowedOrigins(
                        Config.localAddress,
                        Config.interAddress,
                        Config.exterAddress
                    )
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true)
                    .maxAge(3600)
            }
        }
    }

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 建立与mongodb数据库的连接与必要的初始化
            MongoManager.init()
            /*
                get openapi specification from
                eg, http://localhost:8080/v3/api-docs
             */
            SpringApplication.run(ModelCopilotApp::class.java, *args)
        }

        val libraryScope: Scope = Scope()
    }

    /**
     * 启动服务时，先完成对系统库的解析并保存在内存
     */
    @PostConstruct
    fun init() {
        ParseUtil.parseLibrary(libraryScope)
    }
}

