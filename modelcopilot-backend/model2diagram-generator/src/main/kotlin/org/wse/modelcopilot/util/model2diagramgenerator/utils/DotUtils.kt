package org.wse.modelcopilot.util.model2diagramgenerator.utils

import org.wse.modelcopilot.util.model2diagramgenerator.config.Config
import java.io.File
import java.util.*

class DotUtils {
    companion object {
        fun pixelToInches(pixel: Double): String {
            val v = pixel / 72.0
            return String.format(Locale.US, "%6.6f", v)
        }

        fun formatColor(color : Int) : String {
            val v = 0xFFFFFF and color
            var s = "000000" + Integer.toHexString(v).uppercase(Locale.getDefault())
            s = s.substring(s.length - 6)
            return "#$s"
        }

        fun getCommand() : Array<String?> {
            val result = arrayOfNulls<String>(2)
            result[0] = searchDotExe().absolutePath
            // todo 逻辑有待修改，command参数到底需要什么需要确定
            result[1] = "-Tsvg"

            return result
        }

        protected fun searchDotExe(): File {
            var getenv = "C:\\Users\\86135\\AppData\\Local\\Temp\\_graphviz\\dot.exe"//getenvGraphvizDot()
//            var getenv = Config.getGraphicEnv()
            return File(getenv)
        }

        fun getenvGraphvizDot(): String? {
            val env = System.getProperty("GRAPHVIZ_DOT")
            if (StringUtils.isNotEmpty(env)) return StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(env)
            val getenv = System.getenv("GRAPHVIZ_DOT")
            return if (StringUtils.isNotEmpty(getenv)) StringUtils.eventuallyRemoveStartingAndEndingDoubleQuote(getenv) else null
        }

    }
}