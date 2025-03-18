package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureChaining
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.ResolveState
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException
import java.util.Stack
import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty1
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties

/**
 * 分配引用对象
 * @property decl 要设置属性的对象
 * @property propertyName 要设置的属性
 * @property type 要设置的属性的类型
 * @property targetElementName 引用的对象名
 */
open class ReferenceAssignment(
    val decl: Decl,
    val propertyName: String,
    val targetElementName: String,
    val type: KClass<*>,
    val targetScopeName: String? = null
) {
    /// owning element的decl
    var owningElementDecl: Decl? = null

    /// 要进行查找的目标作用域
    var targetScope: Scope? = null

    /// 目前的处理状态
    var resolveState: ResolveState = ResolveState.UNRESOLVED

    /**
     * 处理入口函数
     * @param resolvingStack 目前正在处理的ReferenceAssignment
     * @note 惰性查找
     * 正在处理的会标记为resolving，处理过程中遇到标记为resolving则不处理，
     * 没有查找到表示当前查找的元素依赖其他还未完成的ReferenceAssignment，因此不视为查找失败而是回到上一层。
     * 查找成功时，将这一次成功查找中失败的那些尝试都标记回UNRESOLVED，让他们可以再次尝试。
     */
    fun process(resolvingStack: Stack<ReferenceAssignment> = Stack<ReferenceAssignment>()) {
        resolveState = ResolveState.RESOLVING
        resolvingStack.push(this)

        // 如果指定了feature chain的前一个元素，将这个元素设为目标作用域
        if (!targetScopeName.isNullOrEmpty()) {
            //FIXME 这里以ctx中的字符串作为targetScopeName查找，但存在字符串不是一个简单变量名的情况，会找不到

            // 先找到targetScope对应的decl
            val targetDecl = decl.owningScope.fullResolution(
                name = targetScopeName,
                resolvingStack = resolvingStack,
                visitorDecl = decl.owningScope.owningDecl
            )
                ?: return/*throw ModelConstraintViolationException(
                    "Feature chain member can't find target feature: $targetScopeName",
                    decl
                )*/
            targetScope = targetDecl.ownedScope
        }
        if(setProperty(resolvingStack)) {
            resolveState = ResolveState.RESOLVED
            while (resolvingStack.peek() != this) {
                resolvingStack.pop().resolveState = ResolveState.UNRESOLVED // 将处理这个reference途中尝试处理但没有成功的reference回复初始状态
            }
            resolvingStack.pop() // 弹出this
        }
    }

    /**
     * 在element的作用域内查找对应名称和类型的元素，并赋值给指定的属性
     */
    open fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        val property =
            decl.element::class.memberProperties.find { it.name == propertyName } as KProperty1<Element, *>? // 找到element需要赋值的属性
        if (property != null && property is KMutableProperty1) {
            if (targetScope == null) targetScope = decl.owningScope // 没有feature chain，从当前作用域查找
            val targetElement = targetScope!!.fullResolution(
                name = targetElementName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )?.takeIf { type.isInstance(it.element) }?.element

            if (targetElement != null ) {
                // property数据类型为列表
                if (property.returnType.classifier == List::class) {
                    val list = property.get(decl.element) as MutableList<Element>
                    list.add(targetElement)
                    property.setter.call(decl.element, list)
                } else {
                    property.setter.call(decl.element, targetElement) // 将对应属性赋值为查找到的元素
                }
                return true

            } else { // 找不到
                return false
            }
        } else { // 指定了无法赋值的属性
            throw ModelConstraintViolationException("Element ${decl.element::class.simpleName} property $propertyName set failed.", decl)
        }
    }

    /**
     * 处理需要为匿名元素命名的情况
     */
    open fun nameAnonymous() {}

    /**
     * 如果是Relationship 找到持有该relationship的元素 方便后续处理
     */
    open fun findOwningElementDecl() {
        if (decl.element !is Relationship) return
        owningElementDecl = decl.owningScope.symbolTable[decl.element.owningRelatedElement]
    }

    /**
     * 处理FeatureChain
     * @param featureDecl 持有featureChain的feature的Decl，featureChain保存在其持有的featureChaining中
     * @param resolvingStack 目前正在处理的ReferenceAssignment
     * @return featureChain处理是否成功
     */
    protected fun parseFeatureChain(featureDecl: Decl, resolvingStack: Stack<ReferenceAssignment>): Boolean {
        // 先判断featureChain是否已经解析完成 避免重复解析
        val feature = featureDecl.element as Feature
        if (feature.chainingFeature.isNotEmpty()) {
            return true
        }

        // 先获取所有FeatureChaining
        val featureChainingList = mutableListOf<FeatureChaining>()
        feature.ownedRelationship.forEach{
            if (it is FeatureChaining) featureChainingList.add(it)
        }
        if (featureChainingList.size < 2) { // 数量检查
            throw ModelConstraintViolationException("Feature ${decl.element.declaredName}'s feature chaining must have at least two elements", decl)
        }

        //处理第一个元素
        val name = featureChainingList[0].chainingFeature.declaredName
        var curFeatureDecl : Decl?
        if (name != null) {
            if (targetScope == null) targetScope = decl.owningScope
            curFeatureDecl = targetScope!!.fullResolution(
                name = name,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            if (curFeatureDecl != null) {
                featureChainingList[0].chainingFeature = curFeatureDecl.element as Feature
            } else {
                return false
            }
        } else {
            throw ParsingException("featureChain的第一个元素没有设定名字", featureDecl)
        }

        //处理后面的元素
        var parsedFeatureChain : String = name
        for (i in 1 until featureChainingList.size) {
            parsedFeatureChain = parsedFeatureChain + '.' + featureChainingList[i].chainingFeature.declaredName
            // 从curFeature的作用域及其所有父类的作用域查找
            val targetDecl = featureChainingList[i].chainingFeature.declaredName?.let {
                curFeatureDecl!!.ownedScope.localResolution(
                    name = it,
                    resolvingStack = resolvingStack,
                    visitorDecl = curFeatureDecl!!
                )
            }
            if (targetDecl != null) {
                featureChainingList[i].chainingFeature = targetDecl.element as Feature
                curFeatureDecl = targetDecl
            } else {
                return false
            }
        }

        // 解析成功 设置featureChain相关的派生属性
        featureChainingList.forEach {
            feature.chainingFeature.add(it.chainingFeature)
        }
        feature.featureTarget = featureChainingList.last().chainingFeature
        return true
    }

    /**
     * 该查找没有完成时提示的错误信息
     */
    open fun errorMessage(): String{
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Use undefined $propertyName: '$targetElementName'.\n"
    }
}