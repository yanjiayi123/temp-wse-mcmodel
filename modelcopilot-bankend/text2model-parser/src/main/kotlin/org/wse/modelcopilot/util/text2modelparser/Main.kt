package org.wse.modelcopilot.util.text2modelparser

import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser

class Main {
    companion object {

        /**
         * Text2ModelParser can be built as a runnable jar
         *
         * This is the entry point of the Text2ModelParser
         */
        @JvmStatic
        fun main(args: Array<String>) {
            val parser = SysMLV2CodeParser()
            parser.text2Model("package test;")
        }
    }
}

