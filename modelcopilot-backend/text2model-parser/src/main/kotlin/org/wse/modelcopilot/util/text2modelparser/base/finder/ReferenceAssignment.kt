package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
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
    private val propertyName: String,
    private val targetElementName: String,
    val type: KClass<*>,
    private val targetScopeName: String? = null
) {
    var owningElementDecl: Decl? = null
    var targetScope: Scope? = null
    var isProcessed: Boolean = false

    /**
     * 处理入口函数
     */
    fun process(referenceAssignmentList: List<ReferenceAssignment>) {
        isProcessed = true
        // 如果指定了feature chain的前一个元素，将这个元素设为目标作用域
        if (!targetScopeName.isNullOrEmpty()) {
            // 先找到targetScope对应的decl
            val targetDecl = decl.owningScope.fullResolution(targetScopeName, referenceAssignmentList, decl)
                ?: throw ModelConstraintViolationException(
                    "Feature chain member can't find target feature: $targetScopeName",
                    decl
                )
            targetScope = targetDecl.ownedScope
        }
        setProperty(referenceAssignmentList)
    }

    /**
     * 在element的作用域内查找对应名称和类型的元素，并赋值给指定的属性
     */
    open fun setProperty(referenceAssignmentList: List<ReferenceAssignment>) {
        val property =
            decl.element::class.memberProperties.find { it.name == propertyName } as KProperty1<Element, *>? // 找到element需要赋值的属性
        if (property != null && property is KMutableProperty1) {
            if (targetScope == null) targetScope = decl.owningScope // 没有feature chain，从当前作用域查找
            val targetElement = targetScope!!.fullResolution(targetElementName, referenceAssignmentList, targetScope?.owningDecl)?.takeIf { type.isInstance(it.element) }?.element

            if (targetElement != null ) {
                property.setter.call(decl.element, targetElement) // 将对应属性赋值为查找到的元素
            } else { // 找不到
                throw ModelConstraintViolationException(
                    "Use undefined $propertyName: '$targetElementName'",
                    decl
                )
            }
        } else { // 指定了无法赋值的属性
            throw ModelConstraintViolationException("Element ${decl.element::class.simpleName} property $propertyName set failed.", decl)
        }
    }

    open fun nameAnonymous() {}

    /**
     * 如果是Relationship 找到持有该relationship的元素 方便特化的处理
     */
    fun findOwningElementDecl() {
        if (decl.element !is Relationship) return
        owningElementDecl = decl.owningScope.symbolTable[decl.element.owningRelatedElement]
    }
}