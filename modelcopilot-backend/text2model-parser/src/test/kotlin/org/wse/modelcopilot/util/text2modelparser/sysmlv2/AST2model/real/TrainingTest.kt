package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeFile
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil
import java.nio.file.Files
import java.nio.file.Paths

class TrainingTest {
//    @Test
//    fun trainingTest() {
//        val scope = Scope()
//        ParseUtil.parseLibrary(scope)
//
//        val resourcePath = javaClass.classLoader.getResource("SysMLv2/AST2model/real/training")?.toURI()
//            ?.let { Paths.get(it) }
//            ?: throw IllegalStateException("Resource path not found")
//
//        // 遍历每个子目录
//        val codeFileList = mutableListOf<ModelCodeFile>()
//        Files.newDirectoryStream(resourcePath).use { rootDirs ->
//            rootDirs.filter { Files.isDirectory(it) }.forEach { subDir ->
//                // 每个子目录使用独立的列表
//                // 处理当前子目录的文件
//                Files.newDirectoryStream(subDir).use { files ->
//                    files.filter { Files.isRegularFile(it) }.forEach { file ->
//                        codeFileList.add(
//                            SysMLV2File(
//                                content = Files.readString(file),
//                                name = file.fileName.toString()
//                            )
//                        )
//                    }
//                }
//
//                // 执行当前子目录的操作
//
//                // 自动清空（可省略，因每次循环会新建）
//            }
//        }
//        codeFileList.forEach { file ->
//            println("Testing File: ${file.name}")
//            val workingFiles = codeFileList.toMutableList().apply { remove(file) }
//            val namespace = ModelCodeParser().loadProject(file, workingFiles, scope)
//            assertNotNull(namespace)
//            println("Passed File: ${file.name}")
//        }
//    }
}