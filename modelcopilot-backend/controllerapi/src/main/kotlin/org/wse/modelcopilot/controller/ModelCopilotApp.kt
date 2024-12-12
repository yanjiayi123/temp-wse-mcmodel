package org.wse.modelcopilot.controller

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration

@SpringBootApplication(exclude = [SecurityAutoConfiguration::class])
open class ModelCopilotApp{

    companion object{
        @JvmStatic
        fun main(args: Array<String>) {
            /*
                get openpai specification from
                eg, http://localhost:8080/v3/api-docs
             */
            SpringApplication.run(ModelCopilotApp::class.java, *args)
        }
    }
}

