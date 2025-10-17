package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.util.text2modelparser.backend.Backend
import org.wse.modelcopilot.util.text2modelparser.backend.BackendType
import org.wse.modelcopilot.util.text2modelparser.backend.kerml.KermlBackend
import org.wse.modelcopilot.util.text2modelparser.frontend.FrontendLanguage
import org.wse.modelcopilot.util.text2modelparser.frontend.FrontendPass
import org.wse.modelcopilot.util.text2modelparser.frontend.TextualModel
import org.wse.modelcopilot.util.text2modelparser.frontend.kerml.KermlFrontendPass
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement

/**
 * 管理文本到模型解析的全部流程
 */
class Text2ModelManager {
    val parseContext: ParseContext = ParseContext()
    val textualModel: TextualModel = TextualModel(parseContext)
    var mcModel: MCElement? = null

    /**
     * input textual model
     */
    fun input(fileNames: List<String>, fileContent: List<String>) {
        parseContext.logger.info("Inputing textual model", this::class)
        assert(fileNames.size == fileContent.size)
        for (i in fileNames.indices) {
            textualModel.addFile(fileContent[i], fileNames[i])
        }
    }

    /**
     * parse to target backend type
     */
    fun parse(backendType: BackendType) {
        mcModel = getFrontendPass().run(textualModel)
        val backend = getBackend(backendType)
        //return backend.run(mcModel!!)
    }

    private fun getFrontendPass() : FrontendPass{
        return when(textualModel.primaryFile.language) {
            FrontendLanguage.KERML -> KermlFrontendPass(parseContext)
            FrontendLanguage.SYSML -> TODO()
        }
    }

    private fun getBackend(backendType: BackendType) : Backend {
        return when(backendType) {
            BackendType.KERML -> KermlBackend()
            BackendType.SYSML -> TODO()
        }
    }
}