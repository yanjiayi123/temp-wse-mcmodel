package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeFile
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import java.nio.file.Files
import java.nio.file.Paths

class SimpleTestsTest {
    @Test
    fun simpleTestsTest() {
        val resourcePath = Paths.get(javaClass.classLoader.getResource("SysMLv2/AST2model/real/Simple Tests")!!.toURI())
        val codeFileList = mutableListOf<ModelCodeFile>()
        // 目前支持的文件
        val supportedFileList = mutableListOf(
            "ActionTest.sysml",
            "AllocationTest.sysml",
            "AnalysisTest.sysml",
//           "AssignmentTest.sysml",
            "CommentTest.sysml",
            "ConjugationTest.sysml",
            "ConnectionTest.sysml",
            "ConstraintTest.sysml",
            "ControlNodeTest.sysml",
            "DecisionTest.sysml",
            "DefaultValueTest.sysml",
            "DependencyTest.sysml",
            "EnumerationTest.sysml",
//           "FeaturePathTest.sysml",
            "ImportTest.sysml",
            "ItemTest.sysml",
            "MetadataTest.sysml",
            "MultiplicityTest.sysml",
            "OccurrenceTest.sysml",
//            "ParameterTest.sysml",
            "PartTest.sysml",
            "RequirementTest.sysml",
            "RootPackageTest.sysml",
            "StateTest.sysml"


        )

        Files.list(resourcePath).forEach { filePath ->
            if (Files.isRegularFile(filePath) && filePath.toString().substringAfterLast("\\") in supportedFileList) {
                codeFileList.add(SysMLV2File(Files.readString(filePath), filePath.toString()))
            }
        }

        val scope = Scope()
        ParseUtil.parseLibrary(scope)

        val parser = ModelCodeParser()
        val result = parser.resolveProject(codeFileList, scope)
/*        for (file in codeFileList) {
            val workingFiles = codeFileList.toMutableList()
            workingFiles.remove(file)
            val parser = ModelCodeParser()
            val namespace = parser.resolveSingleFile(file, workingFiles, scope)

            assertNotNull(namespace)
        }*/
    }

}