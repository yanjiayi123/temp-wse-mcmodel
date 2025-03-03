package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty1
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties

/**
 * 分配引用对象
 * @property element 要设置属性的对象
 * @property propertyName 要设置的属性
 * @property elementName 引用的对象名
 * @property type 要设置的属性的类型
 */
open class ReferenceAssignment<T : Element>(
    val element: T,
    private val propertyName: String,
    private val elementName: String,
    val type: KClass<*>,
    val targetScopeName: String? = null
) {
    var decl: Decl? = null
    var targetScope: Scope? = null

    /**
     * 在element的作用域内查找对应名称和类型的元素，并赋值给指定的属性
     */
    @Suppress("UNCHECKED_CAST")
    open fun setProperty() {
        // 如果指定了feature chain的前一个元素，以这个元素作为目标作用域查找
        if (!targetScopeName.isNullOrEmpty()) {
            val targetDecl = decl!!.scope.lookup(targetScopeName).firstOrNull()
                ?: throw ModelConstraintViolationException(
                    "Feature chain member can't find target feature: $targetScopeName",
                    decl!!
                )
            targetScope = targetDecl.scope.children.firstOrNull { it.name == targetScopeName }
        }

        val property =
            element::class.memberProperties.find { it.name == propertyName } as KProperty1<T, *>? // 找到element需要赋值的属性
        if (property != null && property is KMutableProperty1) {
            if (targetScope == null) targetScope = decl!!.scope // 没有feature chain，从当前作用域查找
            val targetElement = if (!elementName.contains("::")) {
                targetScope!!.lookup(elementName).firstOrNull { type.isInstance(it.element) }?.element
            } else {
                targetScope!!.lookupQualified(elementName)?.element?.takeIf { type.isInstance(it) }
            }
// 这里可以访问 targetElement

            if (targetElement != null ) {
                property.setter.call(element, targetElement) // 将对应属性赋值为查找到的元素
            } else { // 找不到
                throw ModelConstraintViolationException(
                    "Use undefined $propertyName: '$elementName'",
                    decl!!
                )
            }
        } else { // 指定了无法赋值的属性
            throw ModelConstraintViolationException("Element ${element::class.simpleName} property $propertyName set failed.", decl!!)
        }

    }
}