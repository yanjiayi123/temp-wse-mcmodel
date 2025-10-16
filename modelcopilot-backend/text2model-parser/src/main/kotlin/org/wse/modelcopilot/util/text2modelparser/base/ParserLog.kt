package org.wse.modelcopilot.util.text2modelparser.base

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import org.wse.modelcopilot.util.text2modelparser.mcmodel.Ref2TextualModel
import java.lang.StackWalker.Option.RETAIN_CLASS_REFERENCE
import kotlin.reflect.KClass

/**
 * 解析使用的日志门面
 * 处理日志信息后调用KotlinLogging实现
 */
class ParserLog(private val log: KLogger) {
    val logList = mutableListOf<String>()

    companion object {
        fun logger(): ParserLog{
            // 使用 StackWalker 获取调用者的类
            val callerClass = StackWalker.getInstance(RETAIN_CLASS_REFERENCE)
                .walk { frames ->
                    frames.skip(1).findFirst().get().declaringClass
                }
            return ParserLog(KotlinLogging.logger(callerClass.simpleName))
        }
    }

    fun info(message: String, caller: KClass<*>, location: Ref2TextualModel? = null) {
        val className = caller.simpleName
        if (location == null) {
            log.info { "[$className] $message" }
        } else {
            log.info { "[$className] $location:$message" }
        }
    }

    fun debug(message: String, caller: KClass<*>, location: Ref2TextualModel? = null) {
        val className = caller.simpleName
        if (location == null) {
            log.debug { "[$className] $message" }
        } else {
            log.debug { "[$className] $location:$message" }
        }
    }

    fun warn(message: String, caller: KClass<*>, location: Ref2TextualModel? = null) {
        val className = caller.simpleName
        if (location == null) {
            log.warn { "[$className] $message" }
        } else {
            log.warn { "[$className] $location:$message" }
        }
    }

    fun error(message: String, caller: KClass<*>, location: Ref2TextualModel? = null) {
        val className = caller.simpleName
        if (location == null) {
            log.error { "[$className] $message" }
        } else {
            log.error { "[$className] $location:$message" }
        }
    }
}