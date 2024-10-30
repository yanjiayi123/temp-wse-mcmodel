package org.wse.modelcopilot.handling

import org.wse.modelcopilot.handling.handlers.SysMLV2SchemaHandler

class Main {
    companion object {

        @JvmStatic
        fun main(args: Array<String>) {
            if (args.size == 1)
                SysMLV2SchemaHandler.generateModelElementClasses(
                    dirToSave = args[0]
                )
        }
    }
}

