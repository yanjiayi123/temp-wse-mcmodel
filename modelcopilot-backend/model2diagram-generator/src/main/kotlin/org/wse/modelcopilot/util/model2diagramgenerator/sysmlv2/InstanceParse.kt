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
            if (instance is NamespaceImpl) return parseNamespace(instance)
            return parsePartialInstance(instance)
        }

        private fun parseNamespace(instance: NamespaceImpl): MutableList<Pair<String, GraphicalElement>> {
            val graphicalElementList: MutableList<Pair<String, GraphicalElement>> = mutableListOf()
            for (ownedRelationShip in instance.ownedRelationship) {
                for (ownedRelatedElement in ownedRelationShip.ownedRelatedElement) {
                    graphicalElementList.addAll(parsePartialInstanceNode(ownedRelatedElement))
                }
            }
            parseLink(instance)
            return graphicalElementList
        }

        private fun parsePartialInstance(instance: Element): MutableList<Pair<String, GraphicalElement>> {
            val graphicalElementList = parsePartialInstanceNode(instance)
            parseLink(instance)
            return graphicalElementList
        }

        private fun parsePartialInstanceNode(instance: Element): MutableList<Pair<String, GraphicalElement>> {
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
            return graphicalElementList
        }

        private fun parseLink(instance: Element) {
            if (instance is AllocationUsage) {
                parseAllocationUsage(instance)
                return
            }
            for (ownedRelationship in instance.ownedRelationship) {
                when (ownedRelationship) {
                    is FeatureTyping -> parseFeatureTyping(ownedRelationship)
                    is Subclassification -> parseSubclassification(ownedRelationship)
                    is Redefinition -> parseSubsetting(ownedRelationship) //Redefinition is a subclass of Subsetting
                    is ReferenceSubsetting -> parseReferenceSubsetting(ownedRelationship)
                    is Subsetting -> parseSubsetting(ownedRelationship)
                    is Annotation -> parseAnnotation(ownedRelationship, instance)
                    else -> parseFeatureMembership(ownedRelationship)
                }

            }
        }

        private fun parseMembership2Compartment(featureMembership: Relationship, innerDiagram: InnerDiagram) {
            if (featureMembership is MembershipExpose) {
                val membership =
                    featureMembership::class.simpleName!!.substring(0, featureMembership::class.simpleName!!.length - 4)
                val element = featureMembership.importedMembership.ownedRelatedElement[0]
                if(element is Usage){
                    parseAllCompartment(element)
                }
                val owner = featureMembership.owningRelatedElement
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    val name = getUsageAllName(element as Usage)
                    val compartmentType = ParseUtils.transMembershipToCompartmentName(membership)
                    (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, mutableListOf(Pair(element.elementId, name)))
                }
            }
            for (element in featureMembership.ownedRelatedElement) {
                if(element is Usage){
                    parseAllCompartment(element)
                }
                val membership =
                    featureMembership::class.simpleName!!.substring(0, featureMembership::class.simpleName!!.length - 4)
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    //todo: FramedConcernMembership拿不到ConcernUsage的名字
                    val name = getUsageAllName(element as Usage)
                    var compartmentType = ParseUtils.transMembershipToCompartmentName(membership)
                    if (featureMembership is RequirementConstraintMembership) {
                        if (featureMembership.kind == RequirementConstraintKind.REQUIREMENT) {
                            compartmentType = "require constraints"
                        } else {
                            compartmentType = "assume constraints"
                        }
                    }
                    (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, mutableListOf(Pair(element.elementId, name)))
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

        private fun parseReferenceSubsetting(referenceSubsetting: ReferenceSubsetting) {
            val from = referenceSubsetting.specific
            val to = if (referenceSubsetting.referencedFeature.chainingFeature.isEmpty()) {
                referenceSubsetting.general
            } else {
                referenceSubsetting.referencedFeature.featureTarget as Element
            }
            createLink(from, to, ExtremityType.TriangleWithFourPoints)
        }

        private fun parseAllocationUsage(instance: AllocationUsage) {
            val from = (instance.ownedElement[0].ownedRelationship[0] as ReferenceSubsetting).general
            val to = (instance.ownedElement[1].ownedRelationship[0] as ReferenceSubsetting).general
            val labelText = AtomicText("allocation")
            createLink(from, to, ExtremityType.Arrow, labelText = labelText)
        }

        private fun parseFeatureMembership(ownedRelationship: Relationship) {
            if (ownedRelationship is RequirementConstraintMembershipImpl || ownedRelationship is ObjectiveMembership) {
                return
            }
            for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                when (ownedRelatedElement) {
                    is Usage -> {
                        //判断feature的isComposite属性
                        val isComposite = ownedRelatedElement.isComposite ?: true
                        val from = ownedRelatedElement
                        val to = ownedRelatedElement.owner
                        to?.let {
                            createLink(
                                from, it,
                                when (isComposite) {
                                    true -> ExtremityType.SolidDiamond
                                    else -> ExtremityType.Diamond
                                }
                            )
                        }
                    }

                    is Definition -> {
                        val to = ownedRelatedElement
                        for (ownedElement in ownedRelatedElement.ownedElement) {
                            if (ownedElement is Definition) {
                                val from = ownedElement
                                createLink(from, to, ExtremityType.CircleWithCross)
                            }

                        }
                    }
                }
                parseLink(ownedRelatedElement)
            }
        }

        private fun parseAnnotation(ownedRelationship: Annotation, from: Element) {
            val to = (ownedRelationship as AnnotationImpl).annotatedElement
            createLink(from, to, ExtremityType.SolidDiamond)
        }

        private fun parseSubsetting(subsetting: Subsetting) {
            val to = if (subsetting.subsettedFeature.chainingFeature.isEmpty()) {
                subsetting.general
            } else {
                subsetting.subsettedFeature.featureTarget as Element
            }
            val from = subsetting.specific
            if(subsetting is Redefinition)
                createLink(from, to, ExtremityType.TriangleWithLine)
            else
                createLink(from, to, ExtremityType.Triangle)
        }

        private fun parseSubclassification(subclassification: Subclassification) {
            val to = subclassification.general
            val from = subclassification.specific
            var ownerNode = nodeMap[to]
            if (ownerNode != null) {
                val name = from.declaredName
                if (name != null){
                    (ownerNode.second as GeneralViewNotation).addBody("relationships", mutableListOf("specialized by $name"))
                }

            }
            ownerNode = nodeMap[from]
            if (ownerNode != null) {
                val name = to.declaredName
                if (name != null){
                    (ownerNode.second as GeneralViewNotation).addBody("relationships", mutableListOf("specializes $name"))
                }

            }
            createLink(from, to, ExtremityType.Triangle)
        }


        private fun parseFeatureTyping(featureTyping: FeatureTyping) {
            if (featureTyping is ConjugatedPortDefinition) {
                return
            }
            val to = if (featureTyping.typedFeature.chainingFeature.isEmpty()) {
                featureTyping.general
            } else {
                featureTyping.typedFeature.featureTarget as Element
            }
            val from = featureTyping.specific
            val ownerNode = nodeMap[to]
            if (ownerNode != null) {
                val name = from.declaredName
                if (name != null){
                    (ownerNode.second as GeneralViewNotation).addBody("relationships", mutableListOf("defines $name"))
                }

            }
            createLink(from, to, ExtremityType.TriangleWithTwoPoints)
        }

        private fun createLink(
            from: Element,
            to: Element,
            extremityType: ExtremityType,
            labelText: AtomicText? = null,
            startText: AtomicText? = null,
            endText: AtomicText? = null
        ) {
            val toNode = nodeMap[to]
            val fromNode = nodeMap[from]
            // todo 目前只能画一个innerDiagram中的link，跨Diagram的link不支持
            if (toNode != null && fromNode != null && toNode.first == fromNode.first) {
                val link = Link(fromNode.second, toNode.second, extremityType, labelText, startText, endText)
                toNode.first.elements.add(link)
            }
        }

        private fun parseOwnedRelatedElement(
            element: Element,
            innerDiagram: InnerDiagram,
            compartmentType: String? = null
        ) {
            when (element) {
                is AnnotatingElement -> parseAnnotatingElement(element)
                is Package -> parsePackage(element, innerDiagram)
                is Definition -> parseDefinition(element, innerDiagram)
                is Usage -> parseUsage(element, innerDiagram,compartmentType)
                else -> InnerDiagram()
            }
        }

        private fun parseAllCompartment(element: Usage, t: String?=null){
//            parseDefaultUsage(element,"features")
//            parseDefaultUsage(element,"members")
            if (element is AllocationUsageImpl){
                parseConnectionUsage(element,"allocate")
                return
            }
            if (element is ConnectionUsageImpl){
                parseConnectionUsage(element,"connect")
                return
            }
            if (element is InterfaceUsageImpl){
                parseInterfaceUsage(element)
                return
            }
            if (element is SuccessionAsUsageImpl){
                parseSuccessionAsUsage(element)
                return
            }
            if (element is FlowConnectionUsage){
                if (element is SuccessionFlowConnectionUsageImpl){
                    parseFlowConnectionUsage(element,"succession")
                }
                else{
                    parseFlowConnectionUsage(element,"")
                }

            }
            parseDefaultUsage(element,ParseUtils.transElement2CompartmentName(element),t)
//            if (element is AttributeUsage) parseDefaultUsage(element,"attributes",t)
//            if (element is EnumerationUsage) parseDefaultUsage(element,"enums",t)
//            if (element is OccurrenceUsage) parseDefaultUsage(element,"occurrences",t)
            if (element is OccurrenceUsage && element.isIndividual == true && element.portionKind == null) parseDefaultUsage(element, "individuals",t)
            if (element is OccurrenceUsage && element.portionKind == PortionKind.TIMESLICE) parseDefaultUsage(element, "timeslices",t)
            if (element is OccurrenceUsage && element.portionKind ==PortionKind.SNAPSHOT) parseDefaultUsage(element,"snapshots",t)
//            if (element is ItemUsage) parseDefaultUsage(element,"items",t)
//            if (element is PartUsage) parseDefaultUsage(element,"parts", t)
//            if (element is PortUsage) parseDefaultUsage(element,"ports", t)
            if (element is PortUsage && element.isEnd == true) parseDefaultUsage(element,"ends",t)
//            if (element is ActionUsage) parseDefaultUsage(element,"actions",t)
//            if (element is PerformActionUsage) parseDefaultUsage(element,"perform actions",t)
//            if (element is StateUsage) parseDefaultUsage(element,"states",t)
//            if (element is ExhibitStateUsage) parseDefaultUsage(element,"exhibit states",t)
//            if (element is CalculationUsage) parseDefaultUsage(element,"cals",t)
//            if (element is ConstraintUsage) parseDefaultUsage(element,"constraints",t)
//            if (element is AssertConstraintUsage) parseDefaultUsage(element,"assert constraints",t)
//            if (element is RequirementUsage) parseDefaultUsage(element,"requirements",t)
//            if (element is SatisfyRequirementUsage) parseDefaultUsage(element,"satisfy requirements",t)
//            if (element is AnalysisCaseUsage) parseDefaultUsage(element,"analyses",t)
//            if (element is VerificationCaseUsage) parseDefaultUsage(element,"verifications",t)
//            if (element is ViewUsage) parseDefaultUsage(element,"views",t)
//            if (element is UseCaseUsage) parseDefaultUsage(element,"use cases",t)
//            if (element is RenderingUsage) parseDefaultUsage(element,"rendering",t)
//            if (element is IncludeUseCaseUsage) parseDefaultUsage(element,"include use cases",t)
        }

        private fun parseUsage(element: Usage, innerDiagram: InnerDiagram,t: String?=null) {
            if(t!=null){
                parseDefaultUsage(element,t)
            }
            else{
                parseAllCompartment(element)
            }
//            parseAllCompartment(element,t)
            for (ownedRelationship in element.ownedRelationship) {
                if (ownedRelationship is ActorMembership || ownedRelationship is FramedConcernMembership || ownedRelationship is MembershipExpose || ownedRelationship is StakeholderMembership || ownedRelationship is SubjectMembership || ownedRelationship is ObjectiveMembership || ownedRelationship is RequirementVerificationMembership || ownedRelationship is RequirementConstraintMembership) {
                    parseMembership2Compartment(ownedRelationship, innerDiagram)
                } else if (ownedRelationship is VariantMembership) {
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseOwnedRelatedElement(ownedRelatedElement, innerDiagram, "variants")
                    }
                } else if (ownedRelationship is StateSubactionMembership) {
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseStateSubactionMembership(
                            ownedRelatedElement,
                            ownedRelationship.kind
                        )
                    }
                } else {
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                    }
                }
            }
        }

        private fun parseStateSubactionMembership(
            element: Element,
            kind: StateSubactionKind?
        ) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                val name = getUsageAllName(element as Usage)
                var prefix = ""
                if (kind != null) {
                    prefix = kind.toString().lowercase()
                }
                (ownerNode.second as GeneralViewNotation).addFeatures("actions", mutableListOf(Pair(element.elementId, "$prefix $name")))
            }
        }

        private fun parseInterfaceUsage(element: InterfaceUsage) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                val name = getUsageAllName(element as Usage)
                val type = ParseUtils.transElement2CompartmentName(element)
                (ownerNode.second as GeneralViewNotation).addFeatures(type, mutableListOf(Pair(element.elementId, name)))
            }
        }

        private fun parseFlowConnectionUsage(element: Element, prefix: String) {
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    val name = getUsageAllName(element as Usage)
                    val elementId = element.elementId
                    when(element.ownedRelationship.size){
                         1 ->{
//                            val of = getRelationshipName(element.ownedRelationship[0])
                             val of = element.ownedRelationship[0].ownedRelatedElement[0].declaredName
                            (ownerNode.second as GeneralViewNotation).addFeatures(
                                ParseUtils.transElement2CompartmentName(element),
                                mutableListOf(Pair(elementId, "$prefix $name of $of"))
                            )
                        }
                        2 -> {
                            var nowPrefix = prefix
                            if (element.ownedRelationship[0] is ParameterMembership)
                                nowPrefix = "message"
                            val from = getRelationshipName(element.ownedRelationship[0])
                            val to = getRelationshipName(element.ownedRelationship[1])
                            (ownerNode.second as GeneralViewNotation).addFeatures(
                            val prefixName = if (nowPrefix.isEmpty()) name else "$nowPrefix $name"
                            (ownerNode.second as GeneralViewNotation).addBody(
                                ParseUtils.transElement2CompartmentName(element),
                                mutableListOf(Pair(elementId, "$prefix $name from $from to $to"))
                            )
                        }

                        3 -> {
                            var nowPrefix = prefix
                            if (element.ownedRelationship[1] is ParameterMembership)
                                nowPrefix = "message"
                            val of = getRelationshipName(element.ownedRelationship[0])
                            val from = getRelationshipName(element.ownedRelationship[1])
                            val to = getRelationshipName(element.ownedRelationship[2])
                            (ownerNode.second as GeneralViewNotation).addFeatures(
                            val prefixName = if (nowPrefix.isEmpty()) name else "$nowPrefix $name"
                            (ownerNode.second as GeneralViewNotation).addBody(
                                ParseUtils.transElement2CompartmentName(element),
                                mutableListOf(Pair(elementId, "$prefix $name of $of from $from to $to"))
                            )
                        }
                    }
                }
            }
        }

        private fun parseConnectionUsage(element: Element,prefix: String) {
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    val name = getUsageAllName(element as Usage)
                    if (element.ownedRelationship.size == 2){
                        val from = getRelationshipName(element.ownedRelationship[0])
                        val to = getRelationshipName(element.ownedRelationship[1])
                        (ownerNode.second as GeneralViewNotation).addFeatures(
                            ParseUtils.transElement2CompartmentName(element),
                            mutableListOf(Pair(elementId, "$name from $from to $to"))
                        )
                    }
                    else if(element.ownedRelationship.size > 2){
                        val relNames = element.ownedRelationship.map { getRelationshipName(it) }
                        val joinedNames = relNames.joinToString(", ")
                        val connectCall = "$prefix($joinedNames)"
                        (ownerNode.second as GeneralViewNotation).addFeatures(
                            ParseUtils.transElement2CompartmentName(element),
                            mutableListOf(Pair(elementId, connectCall))
                        )
                    }
                }
            }
        }

        private fun parseSuccessionAsUsage(element: Element) {
            parseElementRelationships(element, "first", "then")
        }

        private fun parseElementRelationships(element: Element, prefix: String, suffix: String) {
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    val name = getUsageAllName(element as Usage)
                    val from = getRelationshipName(element.ownedRelationship[0])
                    val to = getRelationshipName(element.ownedRelationship[1])
                    (ownerNode.second as GeneralViewNotation).addFeatures(
                        ParseUtils.transElement2CompartmentName(element),
                        mutableListOf(Pair(element.elementId, "$name $prefix $from $suffix $to"))
                    )
                }
            }
        }

        private fun getRelationshipName(relationship: Relationship): String {
            if(relationship.qualifiedName != null) return relationship.qualifiedName!!
            if(relationship.ownedRelatedElement.isNotEmpty()) {
                return when (relationship.ownedRelatedElement[0]) {
                    is ItemFeature -> parseItemFeature(relationship.ownedRelatedElement[0] as ItemFeature)
                    is EventOccurrenceUsage -> parseOccurrenceUsage(relationship.ownedRelatedElement[0] as EventOccurrenceUsage)
                    is ReferenceUsage -> getUsageAllName(relationship.ownedRelatedElement[0] as ReferenceUsage)
                    is ItemFlowEnd -> parseItemFlowEnd(relationship.ownedRelatedElement[0] as ItemFlowEnd)
                    else -> "Noname"
                }
            }
            return "Noname"
        }

        private fun parseOccurrenceUsage(eventOccurrenceUsage: EventOccurrenceUsage): String {
            val referenceSubsetting = (eventOccurrenceUsage.ownedRelationship[0] as ReferenceSubsetting)
            val chainingNames = buildString {
                if (referenceSubsetting.referencedFeature.chainingFeature.isNotEmpty()) {
                    append(referenceSubsetting.referencedFeature.chainingFeature.mapNotNull { it.declaredName }
                        .takeIf { it.isNotEmpty() }
                        ?.joinToString(".") ?: "")
                } else {
                    append(referenceSubsetting.referencedFeature.declaredName)
                }
            }
            return chainingNames
        }

        private fun parseItemFeature(itemFeature: ItemFeature): String {
            var baseName = ""
            if(itemFeature.declaredName != null){
                baseName = itemFeature.declaredName!!
            }
            if (itemFeature.ownedRelationship.isNotEmpty()) {
                val relationship = itemFeature.ownedRelationship[0]
                if (relationship is FeatureTyping){
                    if (relationship.general.declaredName != null){
                        val typedFeature = relationship.general.declaredName!!
                        return if(baseName != ""){
                            "$baseName : $typedFeature"
                        } else{
                            typedFeature
                        }
                    }
                    else if((relationship.general as Feature).chainingFeature.isNotEmpty()){
                        val chainingNames = buildString {
                            append((relationship.general as Feature).chainingFeature.mapNotNull { it.declaredName }
                                .takeIf { it.isNotEmpty() }
                                ?.joinToString(".") ?: "")
                        }
                        return chainingNames
                    }

                }
            }
            return if (baseName == "") "UsageNoname"
            else baseName
        }

        private fun parseItemFlowEnd(itemFlowEnd: ItemFlowEnd) : String {
            return when(itemFlowEnd.ownedRelationship.size) {
                1 -> getUsageAllName(itemFlowEnd.ownedRelationship[0].ownedRelatedElement[0] as Usage)
                2 -> {
                    val refName = getUsageAllName((itemFlowEnd.ownedRelationship[0] as ReferenceSubsetting).referencedFeature as Usage)
                    val baseName = getUsageAllName(itemFlowEnd.ownedRelationship[1].ownedRelatedElement[0] as Usage)
                    "$refName.$baseName"
                }
                else -> "Noname"
            }
        }

        private fun parseDefaultUsage(element: Element, compartmentType: String,t : String ?=null) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                val name = getUsageAllName(element as Usage)
                val elementId = element.elementId
                if (t != null) {
                    (ownerNode.second as GeneralViewNotation).addFeatures(t, mutableListOf(Pair(elementId, name)))
                } else {
                    (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, mutableListOf(Pair(elementId, name)))
                }

            }
        }

        private fun getUsageSuffix(usage: Usage): String {
            var suffix = ""
            if (usage.isOrdered == true) {
                suffix = " ordered "
                suffix += if (usage.isUnique == true) {
                    "unique"
                } else {
                    "nonunique"
                }
            }
            return suffix
        }

        private fun getUsagePrefix(usage: Usage): String {
            var prefix = ""
            if (usage.direction != null) {
                prefix = when (usage.direction) {
                    FeatureDirectionKind.IN -> "in "
                    FeatureDirectionKind.OUT -> "out "
                    FeatureDirectionKind.INOUT -> "inout "
                    else -> ""
                }
            }
            return prefix
        }

        private fun getUsageAllName(usage: Usage): String {
            if (usage.declaredName == null && usage.ownedRelationship.none { it is ReferenceSubsetting }) return "UsageNoname"
            val baseName = usage.declaredName
            val prefix = getUsagePrefix(usage)
            val suffix = getUsageSuffix(usage)
            val usageBounder = parseUsageBounder(usage).let { if (it.isNotEmpty()) "[$it]" else "" }
            val usageValue = parseUsageValue(usage).let { if (it.isNotEmpty()) " = $it" else "" }

            if (usage.ownedRelationship.any { it is Specialization }) {
                val specialization = usage.ownedRelationship.find { it is Specialization } as Specialization
                val chainingName = getUsageChainingName(usage, specialization)

                return when (specialization) {
                    is ReferenceSubsetting -> {
                        if (baseName != null) return "$prefix${usage.declaredName}$suffix"
                        "$prefix$chainingName$suffix"
                    }
                    is Redefinition, is FeatureTyping, is Subsetting -> {
                        if (chainingName == null) return "UsageNoname"
                        "$prefix$baseName$chainingName$usageBounder$usageValue$suffix"
                    }
                    else -> "UsageNoname"
                }
            }

            return prefix + baseName + usageBounder + usageValue + suffix
        }

        private fun getUsageChainingName(usage: Usage, specialization: Specialization): String? {
            return when (specialization) {
                is ReferenceSubsetting -> {
                    if (usage.declaredName != null)
                        return null

                    val chainingNames = buildString {
                        if (specialization.referencedFeature.chainingFeature.isNotEmpty()) {
                            append(specialization.referencedFeature.chainingFeature.mapNotNull { it.declaredName }
                                .takeIf { it.isNotEmpty() }
                                ?.joinToString(".") ?: "")
                        } else {
                            append(specialization.referencedFeature.declaredName)
                        }
                    }
                    chainingNames
                }

                is Redefinition -> {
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
                    ":>>$chainingNames"
                }

                is FeatureTyping -> {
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
                    ":$chainingNames"
                }

                is Subsetting -> {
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
                    ":>$chainingNames"
                }

                else -> null
            }
        }

        private fun parseUsageValue(usage: Usage): String {
            for (element in usage.ownedRelationship) {
                if (element is FeatureValue) return parseFeatureValue(element)
            }
            return ""
        }

        private fun parseFeatureValue(element: FeatureValue): String {
            for (literal in element.ownedRelatedElement) {
                if (literal is LiteralExpression) return parseLiteral(literal)
            }
            return ""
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

            return if (lowerBound == null && upperBound == null) {
                ""
            } else if (lowerBound != null && upperBound != null) {
                "$upperBound..$lowerBound"
            } else {
                upperBound ?: lowerBound!!
            }
        }

        private fun parseFeatureReferenceExpression(element: FeatureReferenceExpression): String? {
            return (element.ownedRelationship[0] as FeatureMembership).memberElement.declaredName
        }

        private fun parseLiteral(element: LiteralExpression): String {
            return when (element) {
                is LiteralInfinity -> "*"
                is LiteralInteger -> element.value.toString()
                is LiteralBoolean -> element.value.toString()
                is LiteralRational -> element.value.toString()
                is LiteralString -> element.value.toString()
                else -> ""
            }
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
                if (ownedRelationship is ActorMembership || ownedRelationship is FramedConcernMembership || ownedRelationship is MembershipExpose || ownedRelationship is StakeholderMembership || ownedRelationship is SubjectMembership || ownedRelationship is ObjectiveMembership || ownedRelationship is RequirementVerificationMembership || ownedRelationship is RequirementConstraintMembership) {
                    parseMembership2Compartment(ownedRelationship, innerDiagram)
                } else if (ownedRelationship is VariantMembership) {
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        if (ownedRelatedElement is EnumerationUsage) {
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                        } else {
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram, "variants")
                        }

                    }
                } else if (ownedRelationship is StateSubactionMembership) {
                    for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                        parseStateSubactionMembership(
                            ownedRelatedElement,
                            ownedRelationship.kind
                        )
                    }
                } else {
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

        private fun parseAnnotatingElement(element: AnnotatingElement) {
            when (element) {
                is Comment -> parseComment(element)
                is TextualRepresentation -> parseTextualRepresentation(element)
            }
        }

        private fun parseTextualRepresentation(element: TextualRepresentation) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                var body = element.body.replace("\t", "").replace("\r", "")
                    .replace("/*", "").replace("\\", "")
                    .replace("*/", "").split("\n").filter { o -> o.isNotEmpty() }.toMutableList()
                val compartmentType = ParseUtils.transElement2CompartmentName(element)
                (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, body.stream().map { o-> Pair(element.elementId, o) }.toList())
            }
        }

        private fun parseComment(element: Comment) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                var body = element.body.replace("\t", "").replace("\r", "")
                    .replace("/*", "").replace("\\", "")
                    .replace("*/", "").split("\n").filter { o -> o.isNotEmpty() }.toMutableList()
                val compartmentType = ParseUtils.transElement2CompartmentName(element)
                (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, body.stream().map { o-> Pair(element.elementId, o) }.toList())
            }
        }
    }
}