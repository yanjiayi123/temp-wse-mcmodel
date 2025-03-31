package org.wse.modelcopilot.util.text2modelparser.base

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.base.finder.FeatureChainAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.FeatureTypingAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.RedefineAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * visitor基类，定义接口和KermlExpression的解析
 */
abstract class BaseVisitor {

    /// Element的创建和管理
    //val registry = ElementRegistry()

    /**
     * 入口函数，实现对单个文件的解析
     * @param file 要解析的文件
     * @param errorListener 解析的错误监听器，保存解析遇到的错误
     * @param globalScope 顶层作用域
     */
    abstract fun parse(file: ModelCodeFile, errorListener: ErrorListener, globalScope: Scope): Element?

}