package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
import org.wse.modelcopilot.util.text2modelparser.exceptions.SemanticException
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
    val type: KClass<*>
) {
    var decl: Decl? = null

    @Suppress("UNCHECKED_CAST")
    open fun setProperty() {
        if (decl != null) {
            val property = element::class.memberProperties.find { it.name == propertyName } as KProperty1<T, *>?
            if (property != null && property is KMutableProperty1) {
                val targetElement = decl!!.scope.lookup(elementName).firstOrNull { type.isInstance(it.element) }?.element
                if (targetElement != null) {
                    property.setter.call(element, targetElement)
                } else {
                    throw SemanticException("Use undefined $propertyName: '$elementName'", decl!!.lineNumber)
                }
            } else {
                throw SemanticException("Element ${element::class.simpleName} property $propertyName set failed.")
            }
        } else {
            throw SemanticException("Element ${element.declaredName} can not find Decl.")
        }
    }
}