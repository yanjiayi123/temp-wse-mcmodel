package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.AnnotationImpl
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.NamespaceImpl
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ExtremityType
import org.wse.modelcopilot.util.diagrambase.diagram.notation.FeatureNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.InnerDiagram
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.ParseUtils

/**
 * Utility class for parsing SysMLv2 model instances into a diagram notation representation.
 */
class InstanceParse {
    companion object {
        private val nodeMap = mutableMapOf<Element, Pair<InnerDiagram, GraphicalElement>>()

        fun parseRoot(instance: Element): MutableList<Pair<String, GraphicalElement>> {
            if (instance is NamespaceImpl) {
                val graphicalElementList: MutableList<Pair<String, GraphicalElement>> = mutableListOf()
                for (ownedRelationShip in instance.ownedRelationship) {
                    for (ownedRelatedElement in ownedRelationShip.ownedRelatedElement) {
                        val innerDiagram = InnerDiagram()
                        parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                        when (innerDiagram.elements[0]) {
                            is GeneralViewNotation -> graphicalElementList.add(
                                Pair((innerDiagram.elements[0] as GeneralViewNotation).name, innerDiagram)
                            )

                            is PackageNotation -> graphicalElementList.add(
                                Pair((innerDiagram.elements[0] as PackageNotation).name, innerDiagram)
                            )
                        }
                    }
                }
                parseLink(instance)
                return graphicalElementList
            } else {
                val graphicalElementList: MutableList<Pair<String, GraphicalElement>> = mutableListOf()
                val innerDiagram = InnerDiagram()
                parseOwnedRelatedElement(instance, innerDiagram)
                when (innerDiagram.elements[0]) {
                    is GeneralViewNotation -> graphicalElementList.add(
                        Pair((innerDiagram.elements[0] as GeneralViewNotation).name, innerDiagram)
                    )

                    is PackageNotation -> graphicalElementList.add(
                        Pair((innerDiagram.elements[0] as PackageNotation).name, innerDiagram)
                    )
                }
                parseLink(instance)
                return graphicalElementList
            }
        }

        private fun parseLink(instance: Element) {
            if (instance is AllocationUsage) {
                parseAllocationUsage(instance)
                return
            }
            for (ownedRelationship in instance.ownedRelationship) {
                when (ownedRelationship) {
                    is FeatureTyping -> parseFeatureTyping(ownedRelationship, instance)
                    is Subclassification -> parseSubclassification(ownedRelationship)
                    is Redefinition -> parseRedefinition(ownedRelationship)
                    is ReferenceSubsetting -> parseReferenceSubsetting(ownedRelationship)
                    is Subsetting -> parseSubsetting(ownedRelationship, instance)
                    is Annotation -> parseAnnotation(ownedRelationship, instance)
                    else -> parseFeatureMembership(ownedRelationship)
                }

            }
        }

        private fun parseReferenceSubsetting(referenceSubsetting: ReferenceSubsetting) {
            val from = referenceSubsetting.specific
            val to = if (referenceSubsetting.referencedFeature.chainingFeature.isEmpty()) {
                referenceSubsetting.general
            } else {
                referenceSubsetting.referencedFeature.featureTarget as Element
            }
            val toNode = nodeMap[to]
            val fromNode = nodeMap[from]
            if (toNode != null && fromNode != null) {
                val link = Link(fromNode.second, toNode.second, ExtremityType.TriangleWithFourPoints)
                toNode.first.elements.add(link)
            }
        }

        private fun parseRedefinition(redefinition: Redefinition) {
            val to = if (redefinition.redefinedFeature.chainingFeature.isEmpty()) {
                redefinition.general
            } else {
                redefinition.redefinedFeature.featureTarget as Element
            }
            val from = redefinition.specific

            val toNode = nodeMap[to]
            val fromNode = nodeMap[from]
            if (toNode != null && fromNode != null) {
                val link = Link(fromNode.second, toNode.second, ExtremityType.TriangleWithLine)
                toNode.first.elements.add(link)
            }
        }

        private fun parseAllocationUsage(instance: AllocationUsage) {
            val fromNode = nodeMap[(instance.ownedElement[0].ownedRelationship[0] as ReferenceSubsetting).general]
            val toNode = nodeMap[(instance.ownedElement[1].ownedRelationship[0] as ReferenceSubsetting).general]
            if (toNode != null && fromNode != null) {
                val labelText = AtomicText("allocation")
                val link = Link(fromNode.second, toNode.second, ExtremityType.Arrow, labelText = labelText)
                toNode.first.elements.add(link)
            }
        }

        private fun parseMembership2Compartment(featureMembership: Relationship, innerDiagram: InnerDiagram) {
            if (featureMembership is MembershipExpose) {
                val membership =
                    featureMembership::class.simpleName!!.substring(0, featureMembership::class.simpleName!!.length - 4)
                val element = featureMembership.importedMembership.ownedRelatedElement[0]
                val owner = featureMembership.owningRelatedElement
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    var name = getUsageAllName(element as Usage)
                    if (name == null) name = ""
                    val compartmentType = ParseUtils.transMembershipToCompartmentName(membership)
                    (ownerNode.second as GeneralViewNotation).addBody(compartmentType, mutableListOf(name))
                }
            }
            for (element in featureMembership.ownedRelatedElement) {
                val membership =
                    featureMembership::class.simpleName!!.substring(0, featureMembership::class.simpleName!!.length - 4)
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    //todo: FramedConcernMembership拿不到ConcernUsage的名字
                    var name = getUsageAllName(element as Usage)
                    if (name == null) name = ""
                    var compartmentType = ParseUtils.transMembershipToCompartmentName(membership)
                    if (featureMembership is RequirementConstraintMembership){
                        if (featureMembership.kind == RequirementConstraintKind.REQUIREMENT){
                            compartmentType = "require constraints"
                        }
                        else{
                            compartmentType = "assume constraints"
                        }
                    }
                    (ownerNode.second as GeneralViewNotation).addBody(compartmentType, mutableListOf(name))
                }
                for (ownedRelationship in featureMembership.ownedRelationship) {
                    if (ownedRelationship is ActorMembership) {
                        parseMembership2Compartment(ownedRelationship, innerDiagram)
                    } else {
                        for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                        }
                    }
                }
            }
        }

        private fun parseFeatureMembership(ownedRelationship: Relationship) {
            if (ownedRelationship is RequirementConstraintMembershipImpl || ownedRelationship is ObjectiveMembership) {
                return
            }
            for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                when (ownedRelatedElement) {
                    is Usage -> {
                        //判断feature的isComposite属性
                        var isComposite = true
                        if (ownedRelatedElement.isComposite != null) {
                            if (ownedRelatedElement.isComposite == false) {
                                isComposite = false
                            }
                        }
                        val fromNode = nodeMap[ownedRelatedElement]
                        val toNode = nodeMap[ownedRelatedElement.owner]
                        if (toNode != null && fromNode != null) {
                            val link = Link(
                                fromNode.second, toNode.second,
                                when (isComposite) {
                                    true -> ExtremityType.SolidDiamond
                                    else -> ExtremityType.Diamond
                                }
                            )
                            toNode.first.elements.add(link)
                        }
                    }

                    is Definition -> {
                        val toNode = nodeMap[ownedRelatedElement]
                        for (ownedElement in ownedRelatedElement.ownedElement) {
                            if (ownedElement is Definition) {
                                val fromNode = nodeMap[ownedElement]
                                if (toNode != null && fromNode != null && toNode.first == fromNode.first) {
                                    val link = Link(fromNode.second, toNode.second, ExtremityType.CircleWithCross)
                                    toNode.first.elements.add(link)
                                }
                            }

                        }
                    }
                }
                parseLink(ownedRelatedElement)
            }
        }

        private fun parseAnnotation(ownedRelationship: Annotation, from: Element) {
            val to = (ownedRelationship as AnnotationImpl).annotatedElement
            val toNode = nodeMap[to]
            val fromNode = nodeMap[from]
            if (toNode != null && fromNode != null) {
                val link = Link(fromNode.second, toNode.second, ExtremityType.SolidDiamond)
                toNode.first.elements.add(link)
            }

        }

        private fun parseSubsetting(subsetting: Subsetting, element: Element) {
            val to = if (subsetting.subsettedFeature.chainingFeature.isEmpty()) {
                subsetting.general
            } else {
                subsetting.subsettedFeature.featureTarget as Element
            }

            val from = subsetting.specific
            val toNode = nodeMap[to]
            val fromNode = nodeMap[from]
            if (toNode != null && fromNode != null) {
                val link = if (subsetting is Redefinition) {
                    Link(fromNode.second, toNode.second, ExtremityType.TriangleWithLine)
                } else {
                    Link(fromNode.second, toNode.second, ExtremityType.Triangle)
                }
                toNode.first.elements.add(link)
            }
        }

        private fun parseSubclassification(subclassification: Subclassification) {
            val to = subclassification.general
            val from = subclassification.specific
            val toNode = nodeMap[to]
            val fromNode = nodeMap[from]
            if (toNode != null && fromNode != null) {
                val link = Link(fromNode.second, toNode.second, ExtremityType.Triangle)
                toNode.first.elements.add(link)
            }
        }


        private fun parseFeatureTyping(featureTyping: FeatureTyping, element: Element) {
            2
            if (featureTyping is ConjugatedPortDefinition) {
                return
            }
            val to = if (featureTyping.typedFeature.chainingFeature.isEmpty()) {
                featureTyping.general
            } else {
                featureTyping.typedFeature.featureTarget as Element
            }
            val from = featureTyping.specific
            val toNode = nodeMap[to]
            val fromNode = nodeMap[from]
            if (toNode != null && fromNode != null) {
                val link = Link(fromNode.second, toNode.second, ExtremityType.TriangleWithTwoPoints)
                toNode.first.elements.add(link)
            }
        }

        private fun parseOwnedRelatedElement(element: Element, innerDiagram: InnerDiagram,compartmentType: String? = null) {
            when (element) {
                is AnnotatingElement -> parseAnnotatingElement(element, innerDiagram)
                is Package -> parsePackage(element, innerDiagram)
                is Definition -> parseDefinition(element, innerDiagram)
                is Usage -> parseUsage(element, innerDiagram,compartmentType)
//                is Feature -> parseFeature(element,innerDiagram)
                else -> InnerDiagram()
            }
        }


        private fun parseUsage(element: Usage, innerDiagram: InnerDiagram,compartmentType: String?=null) {
            when (element) {
                //todo
                is AllocationUsage -> parseConnectionUsage(element, "allocations")

                is ConnectionUsageImpl -> parseConnectionUsage(element, "connections")
                //todo
//                is TransitionUsage -> parseConnectionUsage(element, "transitions")
                is SuccessionAsUsage -> parseSuccessionAsUsage(element,"successions")
                is SuccessionFlowConnectionUsage -> parseFlowConnectionUsage(element,"succession")
                is FlowConnectionUsage -> parseFlowConnectionUsage(element,"")
                else -> parseDefaultUsage(element, innerDiagram,compartmentType)
            }
            for (ownedRelationship in element.ownedRelationship) {
                if (ownedRelationship is ActorMembership || ownedRelationship is FramedConcernMembership || ownedRelationship is MembershipExpose || ownedRelationship is StakeholderMembership || ownedRelationship is SubjectMembership || ownedRelationship is ObjectiveMembership || ownedRelationship is RequirementVerificationMembership || ownedRelationship is RequirementConstraintMembership) {
                    parseMembership2Compartment(ownedRelationship, innerDiagram)
                }
                else if(ownedRelationship is VariantMembership){
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseOwnedRelatedElement(ownedRelatedElement, innerDiagram,"variants")
                    }
                }
                else if (ownedRelationship is StateSubactionMembership){
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseStateSubactionMembership(
                            ownedRelatedElement,
                            innerDiagram,
                            (ownedRelationship as StateSubactionMembership).kind
                        )
                    }
                }
                else {
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                    }
                }
            }
        }

        private fun parseStateSubactionMembership(element: Element,innerDiagram: InnerDiagram,kind: StateSubactionKind?){
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                var name = getUsageAllName(element as Usage)
                if (name == null) name = ""
                var prefix = ""
                if (kind != null){
                    prefix = kind.toString().lowercase()
                }
                (ownerNode.second as GeneralViewNotation).addBody("actions", mutableListOf("$prefix $name"))
            }
        }

        private fun parseFlowConnectionUsage(element: Element, prefix: String){
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    var name = getUsageAllName(element as Usage)
                    if (name == null) name = "NonameConnection"
                    var from = element.ownedRelationship[0].qualifiedName
                    if (from == null){
//                        from = "NonameReference"
                        from = getUsageAllName((element.ownedRelationship[0].ownedRelatedElement[0])as ReferenceUsage)
                    }
                    var to = element.ownedRelationship[1].qualifiedName
                    if (to == null){
//                        to = "NonameReference"
                        to = getUsageAllName((element.ownedRelationship[1].ownedRelatedElement[0])as ReferenceUsage)
                    }
                    (ownerNode.second as GeneralViewNotation).addBody(
                        "flows",
                        mutableListOf("$name from $from to $to")
                    )
                }
            }
        }

        private fun parseConnectionUsage(element: Element, compartmentType: String) {
            if (element is InterfaceUsage) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    var name = getUsageAllName(element as Usage)
                    if (name == null) name = ""
                    val type = ParseUtils.transElement2CompartmentName(element)
                    (ownerNode.second as GeneralViewNotation).addBody(type, mutableListOf(name))
                }
            }
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    var name = getUsageAllName(element as Usage)
                    if (name == null) name = "NonameConnection"
                    var from = element.ownedRelationship[0].qualifiedName
                    if (from == null) {
//                        from = "NonameReference"
                        from = getUsageAllName((element.ownedRelationship[0].ownedRelatedElement[0]) as ReferenceUsage)
                    }
                    var to = element.ownedRelationship[1].qualifiedName
                    if (to == null) {
//                        to = "NonameReference"
                        to = getUsageAllName((element.ownedRelationship[1].ownedRelatedElement[0]) as ReferenceUsage)
                    }
                    (ownerNode.second as GeneralViewNotation).addBody(
                        compartmentType,
                        mutableListOf("$name connect $from to $to")
                    )
                }
            }
        }
        private fun parseSuccessionAsUsage(element: Element, compartmentType: String) {
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    var name = getUsageAllName(element as Usage)
                    if (name == null) name = "NonameConnection"
                    var from = element.ownedRelationship[0].qualifiedName
                    if (from == null){
                        from = getUsageAllName((element.ownedRelationship[0].ownedRelatedElement[0])as ReferenceUsage)
                    }
                    var to = element.ownedRelationship[1].qualifiedName
                    if (to == null){
                        to = getUsageAllName((element.ownedRelationship[1].ownedRelatedElement[0])as ReferenceUsage)
                    }
                    (ownerNode.second as GeneralViewNotation).addBody(
                        compartmentType,
                        mutableListOf("$name first $from then $to")
                    )
                }
            }
        }

        private fun parseDefaultUsage(element: Element, innerDiagram: InnerDiagram,compartmentType: String?=null) {
            val stereo = element::class.simpleName!!.substring(0, element::class.simpleName!!.length - 4)
//            if (element.owner != null && element.owner !is Package) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    var name = getUsageAllName(element as Usage)
                    if (name == null) name = ""
                    if (compartmentType != null){
                        (ownerNode.second as GeneralViewNotation).addBody(compartmentType, mutableListOf(name))
                    }
                    else{
                        val type = ParseUtils.transElement2CompartmentName(element)
                        (ownerNode.second as GeneralViewNotation).addBody(type, mutableListOf(name))
                    }

                }
//            }
//            else {
//                val stereos = ParseUtils.transClassNameToStereo(stereo)
//                val name = getUsageAllName(element as Usage)
//                val usageNode = GeneralViewNotation(stereos, name)
//                innerDiagram.elements.add(usageNode)
//                nodeMap[element] = Pair(innerDiagram, usageNode)
//            }
        }

        private fun getUsageName(usage: Usage): String? {
            //if(usage.declaredName==null)  return "UsageNoname"
            if (usage is EnumerationUsage) {
                if (usage.declaredName == null) {
                    if (usage.ownedElement[0] is LiteralInteger) {
                        return "=" + (usage.ownedElement[0] as LiteralInteger).value.toString()
                    }
                }
            }
            if (usage.declaredName == null && usage.ownedRelationship.none{ it is ReferenceSubsetting }) return "UsageNoname"
            var suffix = ""
            if (usage.isOrdered == true) {
                suffix = " ordered "
                suffix += if (usage.isUnique == true) {
                    "unique"
                } else {
                    "nonunique"
                }
            }
            var prefix = ""
            if (usage.direction != null) {
                prefix = when (usage.direction) {
                    FeatureDirectionKind.IN -> "in "
                    FeatureDirectionKind.OUT -> "out "
                    FeatureDirectionKind.INOUT -> "inout "
                    else -> ""
                }
            }
            val specialization = usage.ownedRelationship.find { it is Specialization } as? Specialization
                ?: return prefix + usage.declaredName + suffix
//            val specialization = usage.ownedRelationship.find{it is Specialization} as? Specialization?:return usage.declaredName
            return when (specialization) {
                is ReferenceSubsetting -> {
                    if(usage.declaredName!=null)
                        return "$prefix${usage.declaredName}$suffix"
//                    val baseName = specialization.referencedFeature.declaredName
//                    val baseName = specialization.referencedFeature.declaredName
                    val chainingNames = buildString {
                        if (specialization.referencedFeature.chainingFeature.isNotEmpty()) {
                            append(specialization.referencedFeature.chainingFeature.mapNotNull { it.declaredName }
                                .takeIf { it.isNotEmpty() }
                                ?.joinToString(".") ?: "")
                        }
                        else{
                            append(specialization.referencedFeature.declaredName)
                        }
                    }
                    "$prefix$chainingNames$suffix"
                }

                is Redefinition -> {
                    val baseName = usage.declaredName
                    val chainingNames = buildString {
                        if (specialization.redefinedFeature.chainingFeature.isEmpty()) {
                            append(specialization.general.declaredName)
                        } else {
                            append(
                                specialization.redefinedFeature.chainingFeature.mapNotNull { it.declaredName }
                                    .takeIf { it.isNotEmpty() }
                                    ?.joinToString(".") ?: return null
                            )
                        }
                    }
                    "$prefix$baseName:>>$chainingNames$suffix"
                }

                is FeatureTyping -> {
                    val baseName = usage.declaredName
                    val chainingNames = buildString {
                        if (specialization.typedFeature.chainingFeature.isEmpty()) {
                            append(specialization.general.declaredName)
                        } else {
                            append(
                                specialization.typedFeature.chainingFeature.mapNotNull { it.declaredName }
                                    .takeIf { it.isNotEmpty() }
                                    ?.joinToString(".") ?: return null
                            )
                        }
                    }
                    "$prefix$baseName:$chainingNames$suffix"
                }

                is Subsetting -> {
                    val baseName = usage.declaredName
                    val chainingNames = buildString {
                        if (specialization.subsettedFeature.chainingFeature.isEmpty()) {
                            append(specialization.general.declaredName)
                        } else {
                            append(
                                specialization.subsettedFeature.chainingFeature.mapNotNull { it.declaredName }
                                    .takeIf { it.isNotEmpty() }
                                    ?.joinToString(".") ?: return null
                            )
                        }
                    }
                    "$prefix$baseName:>$chainingNames$suffix"
                }

                else -> null
            }
        }

        private fun getUsageAllName(usage: Usage): String? {
            var elementName = ""
                elementName = getUsageName(usage)?.toString()?: "UsageNoname"

//            when(usage.ownedRelationship[0]){
//                is FeatureTyping ->
//                is Subclassification -> parseSubclassification(ownedRelationship)
//                is Redefinition -> parseRedefinition(ownedRelationship, instance)
//                is ReferenceSubsetting -> parseReferenceSubsetting(ownedRelationship, instance)
//                is Subsetting -> parseSubsetting(ownedRelationship, instance)
//                is Annotation -> parseAnnotation(ownedRelationship, instance)
//                else -> parseFeatureMembership(ownedRelationship)
//            }
//            var elementDeclareName = usage.declaredName
//            if (element.declaredName == null) {
//                elementDeclareName = "UsageNoname"
//            }
//            val usageType = parseUsageType(element as Usage)
            val usageBounder = parseUsageBounder(usage)
//            var elementName = ParseUtils.removeQuotation(elementDeclareName)
//            if (usageType != "") {
//                elementName += ": $usageType"
//
//            }
            if (usageBounder != "") {
                elementName += "[$usageBounder]"
            }
            return elementName!!
        }

        private fun parseUsageBounder(element: Usage): String {
            for (subElement in element.ownedElement) {
                if (subElement is MultiplicityRange) {
                    return parseMultiplicityRange(subElement)
                }
            }
            return ""
        }

        private fun parseMultiplicityRange(element: MultiplicityRange): String {
            val lowerBound = when (element.lowerBound) {
                is LiteralExpression -> parseLiteral(element.lowerBound as LiteralExpression)
                is FeatureReferenceExpression -> parseFeatureReferenceExpression(element.lowerBound as FeatureReferenceExpression)
                else -> null
            }
            val upperBound = when (element.upperBound) {
                is LiteralExpression -> parseLiteral(element.upperBound as LiteralExpression)
                is FeatureReferenceExpression -> parseFeatureReferenceExpression(element.upperBound as FeatureReferenceExpression)
                else -> null
            }

            if (lowerBound == null && upperBound == null) {
                return ""
            } else if (lowerBound != null && upperBound != null) {
                return upperBound + ".." + lowerBound
            } else {
                if (upperBound != null) {
                    return upperBound
                } else {
                    return lowerBound!!
                }
            }
        }

        private fun parseFeatureReferenceExpression(element: FeatureReferenceExpression): String? {
            return (element.ownedRelationship[0] as FeatureMembership).memberElement.declaredName
        }

        private fun parseLiteral(element: LiteralExpression): String {
            when (element) {
                is LiteralInfinity -> return "*"
                is LiteralInteger -> return element.value.toString()
                is LiteralBoolean -> return element.value.toString()
                is LiteralRational -> return element.value.toString()
                is LiteralString -> return element.value.toString()
                else -> return ""
            }
        }

        private fun parseUsageType(element: Usage): String {
            for (subElement in element.ownedRelationship) {
                when (subElement) {
                    is ConjugatedPortTyping -> return subElement.conjugatedPortDefinition.declaredName.toString()
                    is FeatureTyping -> return getFeatureTypingFatherName(subElement)
//                    is Subsetting -> return "::>"+subElement.ownedRelatedElement[0]
                }
            }
            return ""
        }

        private fun getFeatureTypingFatherName(element: FeatureTyping): String {
            return element.general.declaredName.toString()
        }

        private fun parseDefinition(element: Definition, innerDiagram: InnerDiagram) {
            if (element !is ConjugatedPortDefinition) {
                val stereo = element::class.simpleName!!.substring(0, element::class.simpleName!!.length - 4)
                val stereos = ParseUtils.transClassNameToStereo(stereo)
                val name = ParseUtils.removeQuotation(element.declaredName)
                val defNode = GeneralViewNotation(stereos, name)
                innerDiagram.elements.add(defNode)
                nodeMap[element] = Pair(innerDiagram, defNode)
            }
            for (ownedRelationship in element.ownedRelationship) {
                if (ownedRelationship is ActorMembership || ownedRelationship is FramedConcernMembership || ownedRelationship is MembershipExpose || ownedRelationship is StakeholderMembership || ownedRelationship is SubjectMembership || ownedRelationship is ObjectiveMembership|| ownedRelationship is RequirementVerificationMembership|| ownedRelationship is RequirementConstraintMembership) {
                    parseMembership2Compartment(ownedRelationship, innerDiagram)
                }
                else if(ownedRelationship is VariantMembership){
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        if (ownedRelatedElement is EnumerationUsage){
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                        }
                        else{
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram,"variants")
                        }

                    }
                }
                else if (ownedRelationship is StateSubactionMembership){
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseStateSubactionMembership(
                            ownedRelatedElement,
                            innerDiagram,
                            (ownedRelationship as StateSubactionMembership).kind
                        )
                    }
                }
                else {
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                    }
                }
            }
        }

        private fun parsePackage(element: Package, innerDiagram: InnerDiagram) {
            val packageName = ParseUtils.removeQuotation(element.declaredName)
            val packageNotation = PackageNotation(packageName)
            val packageInnerDiagram = InnerDiagram()
            for (ownedRelationship in element.ownedRelationship) {
                for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                    parseOwnedRelatedElement(ownedRelatedElement, packageInnerDiagram)
                }
            }
            packageNotation.setInnerDiagram(packageInnerDiagram)

            innerDiagram.elements.add(packageNotation)
        }

        private fun parseAnnotatingElement(element: AnnotatingElement, innerDiagram: InnerDiagram) {
            when (element) {
                is Comment -> parseComment(element, innerDiagram)
                is TextualRepresentation -> parseTextualRepresentation(element, innerDiagram)
            }
        }

        private fun parseTextualRepresentation(element: TextualRepresentation, innerDiagram: InnerDiagram) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                var body = element.body.replace("\t", "").replace("\r", "")
                    .replace("/*", "").replace("\\", "")
                    .replace("*/", "").split("\n").filter { o -> o.isNotEmpty() }.toMutableList()
                val compartmentType = ParseUtils.transElement2CompartmentName(element)
                (ownerNode.second as GeneralViewNotation).addBody(compartmentType, body)
            }
        }

        private fun parseComment(element: Comment, innerDiagram: InnerDiagram) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                var body = element.body.replace("\t", "").replace("\r", "")
                    .replace("/*", "").replace("\\", "")
                    .replace("*/", "").split("\n").filter { o -> o.isNotEmpty() }.toMutableList()
                val compartmentType = ParseUtils.transElement2CompartmentName(element)
                (ownerNode.second as GeneralViewNotation).addBody(compartmentType, body)
            }
        }

        private fun isLeaf(element: Element): Boolean {
            return element.ownedRelationship.isEmpty()
        }
    }
}