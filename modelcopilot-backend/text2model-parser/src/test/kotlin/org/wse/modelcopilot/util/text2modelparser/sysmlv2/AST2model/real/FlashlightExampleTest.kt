package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeFile
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import java.nio.file.Files
import java.nio.file.Paths

class FlashlightExampleTest {
//    @Test
//    fun analysisExamplesTest() {
//        val resourcePath =
//            Paths.get(javaClass.classLoader.getResource("SysMLv2/AST2model/real/Flashlight Example")!!.toURI())
//        val codeFileList = mutableListOf<ModelCodeFile>()
//
//        Files.list(resourcePath).forEach { filePath ->
//            if (Files.isRegularFile(filePath)) {
//                codeFileList.add(SysMLV2File(Files.readString(filePath), filePath.toString()))
//            }
//        }
//
//        val scope = Scope()
//        ParseUtil.parseLibrary(scope)
//
//        for (file in codeFileList) {
//            println("Test File:${file.name}")
//            val workingFiles = codeFileList.toMutableList()
//            workingFiles.remove(file)
//            val parser = ModelCodeParser()
//            val namespace = parser.loadProject(file, workingFiles, scope)
//            assertNotNull(namespace)
//            println("Pass File:${file.name}")
//        }
//    }
}