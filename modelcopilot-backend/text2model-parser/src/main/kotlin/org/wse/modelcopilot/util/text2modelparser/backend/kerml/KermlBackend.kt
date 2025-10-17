package org.wse.modelcopilot.util.text2modelparser.backend.kerml

import org.wse.modelcopilot.util.text2modelparser.backend.Backend
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement

class KermlBackend : Backend {
    override fun run(input: MCElement): Any {
        input.parseContext.logger.info("Executing Kerml Backend", this::class)
        TODO("Not yet implemented")
    }
}