package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

/**
 * 和特化相关的ReferenceAssignment的共同父类
 */
open class SpecializationAssignment(
    decl: Decl,
    val generalName: String? = null,
    val specificName: String? = null,
    targetScopeName: String? = null
):ReferenceAssignment(decl, generalName?:"", "", Feature::class, targetScopeName) {

    var generalDecl: Decl? = null
    var specificDecl: Decl? = null

    /**
     * 寻找父类和子类元素
     * 查找成功会为generalDecl和specificDecl赋值并返回true
     * 否则返回false
     */
    protected fun findElement(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        decl.element as Specialization
        if (targetScope == null) targetScope = decl.owningScope

        // 处理特化中存在featureChain的情况
        if (decl.element.ownedRelatedElement.size == 1 && decl.element.ownedRelatedElement[0] is Feature) {
            if (generalName == null) { // 父类是featureChain
                if (!parseFeatureChain(decl.element.ownedRelatedElement[0] as Feature, resolvingStack)) return false
                generalDecl = decl.owningScope.findDecl(decl.element.ownedRelatedElement[0])
            } else { // 子类是featureChain
                if (!parseFeatureChain(decl.element.ownedRelatedElement[0] as Feature, resolvingStack)) return false
                specificDecl = decl.owningScope.findDecl(decl.element.ownedRelatedElement[0])
            }
        }
        if (decl.element.ownedRelatedElement.size == 2 && decl.element.ownedRelatedElement[0] is Feature && decl.element.ownedRelatedElement[1] is Feature) {
            // 父类和子类都是featureChain
            if (!parseFeatureChain(decl.element.ownedRelatedElement[0] as Feature, resolvingStack)) return false
            specificDecl = decl.owningScope.findDecl(decl.element.ownedRelatedElement[0])
            if (!parseFeatureChain(decl.element.ownedRelatedElement[1] as Feature, resolvingStack)) return false
            generalDecl = decl.owningScope.findDecl(decl.element.ownedRelatedElement[1])
        }

        // 按名称查找的情况
        if (generalName != null) { // 有父类元素要按名查找
            generalDecl = if ((decl.element is Redefinition || decl.element is ReferenceSubsetting) && decl.element.owningRelatedElement?.declaredName == generalName) { // redefine和referenceSubsetting中可能有和父类元素重名的情况
                targetScope!!.fullResolution(
                    name = generalName,
                    resolvingStack = resolvingStack,
                    visitorDecl = targetScope?.owningDecl,
                    exceptDecl = owningElementDecl!!
                )
            } else {
                targetScope!!.fullResolution(
                    name = generalName,
                    resolvingStack = resolvingStack,
                    visitorDecl = targetScope?.owningDecl
                )
            }
            if (generalDecl == null) { // 查找失败
                return false
            }
        }
        if (specificName != null) { // 有子类元素要按名查找
            specificDecl = targetScope!!.fullResolution(
                name = specificName,
                resolvingStack = resolvingStack,
                visitorDecl = targetScope?.owningDecl
            )
            if (specificDecl == null) { // 查找失败
                return false
            }
        }
        return true
    }

    /**
     * 设置特化和泛化关系
     */
    protected fun setSpecialization(specificDecl: Decl, generalDecl: Decl) {
        if (decl.element !is Specialization) {
            throw ModelConstraintViolationException("Specialization failed.", decl)
        }
        decl.element.specific = specificDecl.element as Type
        decl.element.general = generalDecl.element as Type
        specificDecl.generalDecl.add(generalDecl)
    }
}