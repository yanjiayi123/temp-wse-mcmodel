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

@SpringBootApplication(exclude = [SecurityAutoConfiguration::class])
open class ModelCopilotApp{

    @Bean
    open fun corsConfigurer(): WebMvcConfigurer {
        return object : WebMvcConfigurer {
            override fun addCorsMappings(registry: CorsRegistry) {
                registry.addMapping("/**")
                    .allowedOrigins(
                        "http://localhost:5173", // 鍓嶇寮�鍙戝湴鍧�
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
            /*
                get openpai specification from
                eg, http://localhost:8080/v3/api-docs
             */
            SpringApplication.run(ModelCopilotApp::class.java, *args)
        }

        val libraryScope: Scope = Scope()
    }

    /**
     * 解析系统库并保存 后续调用直接读取 
     */
    @PostConstruct
    fun init() {
        ParseUtil.parseLibrary(libraryScope)
    }
}

