package org.wse.modelcopilot.handling

import org.wse.modelcopilot.handling.handlers.KerMLExSchemaHandler

class Main {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
            /*if (args.size in 1..2) {
                val type = if (WSEGenerationType.values().any { it.name == args[1] })
                    WSEGenerationType.valueOf(args[1])
                else
                    null

                if (type != null)
                    KerMLExSchemaHandler.generate(
                        dirToSave = args[0],
                        genType = type
                    )
                else
                    KerMLExSchemaHandler.generate(
                        dirToSave = args[0]
                    )
            }*/
            SysMLV2SchemaHandler.generate(dirToSave = "D:\\Code\\test\\javacode")

        }
    }
}

