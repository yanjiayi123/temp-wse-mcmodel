package org.wse.modelcopilot.util.text2modelparser.text2mcmodel

import org.wse.modelcopilot.util.text2modelparser.backend.BackendType
import java.nio.file.Files
import java.nio.file.Paths
import org.wse.modelcopilot.util.text2modelparser.base.Text2ModelManager
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCNamespace

object TestUtil {
    fun parseSingleFile2MCModel(path: String) : MCNamespace {
        val resource = this::class.java.classLoader.getResource(path)
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)
        val name = file.fileName.toString()

        val manager = Text2ModelManager()
        manager.input(listOf(name), listOf(text))
        manager.parse(BackendType.KERML)
        return manager.mcModel!! as MCNamespace
    }
}