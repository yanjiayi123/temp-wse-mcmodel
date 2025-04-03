package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation
import org.wse.modelcopilot.metamodel.generated.kerml.elements.impl.AnnotationImpl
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
object InstanceParse {
        private val nodeMap = mutableMapOf<Element, Pair<InnerDiagram, GraphicalElement>>()
        /**
         * Main method to parse the root instance of the model.
         * It determines whether the instance is a NamespaceImpl or a generic element
         * and then calls the appropriate parsing method.
         * @param instance The SysML element to parse.
         * @return A list of pairs containing the name and corresponding graphical element.
         */
        fun parseRoot(instance: Element): MutableList<Pair<String, GraphicalElement>> {
            if (instance is Namespace) return parseNamespace(instance)
            return parsePartialInstance(instance)
        }

        /**
         * Parse a namespace instance and its owned relationships.
         * This method adds all related elements of the namespace to the graphical element list.
         * @param instance The namespace element to parse.
         * @return A list of pairs containing the name and corresponding graphical element.
         */
        private fun parseNamespace(instance: Namespace): MutableList<Pair<String, GraphicalElement>> {
            val graphicalElementList: MutableList<Pair<String, GraphicalElement>> = mutableListOf()
            for (ownedRelationShip in instance.ownedRelationship) {
                for (ownedRelatedElement in ownedRelationShip.ownedRelatedElement) {
                    graphicalElementList.addAll(parsePartialInstanceNode(ownedRelatedElement))
                }
            }
            parseLink(instance)
            return graphicalElementList
        }

        /**
         * Parse a partial instance of an element and create graphical elements for it.
         *
         * A "partial" refers to an incomplete or fragmentary definition of a SysML element,
         * typically representing a portion of a full model element defined across one or more packages.
         * In this context, it often means only part of a SysML package is being parsed (e.g., one file in a multi-file package).
         *
         * @param instance The SysML element to parse.
         * @return A list of pairs containing the name and corresponding graphical element.
         */
        private fun parsePartialInstance(instance: Element): MutableList<Pair<String, GraphicalElement>> {
            val graphicalElementList = parsePartialInstanceNode(instance)
            parseLink(instance)
            return graphicalElementList
        }

        /**
         * Parse a partial instance node and create an inner diagram.
         * It identifies the type of graphical notation and adds it to the list of elements.
         * @param instance The element to parse.
         * @return A list of pairs containing the name and corresponding graphical element.
         */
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

        /**
         * Parse and handle links (relationships) associated with the instance element.
         * This method creates the appropriate links between related elements.
         * @param instance The SysML element to parse links for.
         */
        private fun parseLink(instance: Element) {
            // Specific parsing for AllocationUsage type
            if (instance is AllocationUsage) {
                parseAllocationUsage(instance)
                return
            }
            // General parsing for various relationship types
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

        /**
         * Parse membership and add it to the corresponding compartment in the diagram.
         * @param featureMembership The feature membership relationship to parse.
         * @param innerDiagram The inner diagram to add the compartment information to.
         */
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
                    val name = getUsageFullName(element as Usage)
                    val compartmentType = ParseUtils.transMembershipToCompartmentName(membership)
                    (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, mutableListOf(Pair(element.elementId, name)))
                }
            }
            for (element in featureMembership.ownedRelatedElement) {
                if(element is Usage){
                    parseAllCompartment(element)
                }
                val membershipTypeName =
                    featureMembership::class.simpleName!!.substring(0, featureMembership::class.simpleName!!.length - 4)
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    val name = getUsageFullName(element as Usage)
                    var compartmentType = ParseUtils.transMembershipToCompartmentName(membershipTypeName)
                    if (featureMembership is RequirementConstraintMembership) {
                        compartmentType = if (featureMembership.kind == RequirementConstraintKind.REQUIREMENT) {
                            "require constraints"
                        } else {
                            "assume constraints"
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

        /**
         * Parse a reference subsetting relationship and create a link between the specific and general elements.
         * This method checks whether the referenced feature has a chaining feature and appropriately handles the link creation.
         * @param referenceSubsetting The reference subsetting relationship to parse.
         */
        private fun parseReferenceSubsetting(referenceSubsetting: ReferenceSubsetting) {
            val from = referenceSubsetting.specific
            val to = if (referenceSubsetting.referencedFeature.chainingFeature.isEmpty()) {
                referenceSubsetting.general
            } else {
                referenceSubsetting.referencedFeature.featureTarget as Element
            }
            createLink(from, to, ExtremityType.TriangleWithFourPoints)
        }

        /**
         * Parse an allocation usage relationship and create a link between the two involved elements.
         * This method specifically labels the link as "allocation".
         * @param instance The allocation usage instance to parse.
         */
        private fun parseAllocationUsage(instance: AllocationUsage) {
            val from = (instance.ownedElement[0].ownedRelationship[0] as ReferenceSubsetting).general
            val to = (instance.ownedElement[1].ownedRelationship[0] as ReferenceSubsetting).general
            val labelText = AtomicText("allocation")
            createLink(from, to, ExtremityType.Arrow, labelText = labelText)
        }

        /**
         * Parse a feature membership relationship and create the appropriate link based on the type of feature.
         * This method handles composite features and defines the link extremity types (e.g., solid diamond or diamond).
         * @param ownedRelationship The feature membership relationship to parse.
         */
        private fun parseFeatureMembership(ownedRelationship: Relationship) {
            if (ownedRelationship is RequirementConstraintMembershipImpl || ownedRelationship is ObjectiveMembership) {
                return
            }
            for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                when (ownedRelatedElement) {
                    is Usage -> {
                        //判断feature的isComposite属性
                        val isComposite = ownedRelatedElement.isComposite ?: true
                        val to = ownedRelatedElement.owner
                        to?.let {
                            createLink(
                                ownedRelatedElement, it,
                                when (isComposite) {
                                    true -> ExtremityType.SolidDiamond
                                    else -> ExtremityType.Diamond
                                }
                            )
                        }
                    }

                    is Definition -> {
                        if(ownedRelatedElement.owner != null) {
                            createLink(ownedRelatedElement, ownedRelatedElement.owner!!, ExtremityType.CircleWithCross)
                        } else {
                            for (ownedElement in ownedRelatedElement.ownedElement) {
                                if (ownedElement is Definition) {
                                    createLink(ownedElement, ownedRelatedElement, ExtremityType.CircleWithCross)
                                }
                            }
                        }
                    }
                }
                parseLink(ownedRelatedElement)
            }
        }

        /**
         * Parse an annotation relationship and create a link between the annotated element and the annotating element.
         * @param ownedRelationship The annotation relationship to parse.
         * @param from The element being annotated.
         */
        private fun parseAnnotation(ownedRelationship: Annotation, from: Element) {
            val to = (ownedRelationship as AnnotationImpl).annotatedElement
            createLink(from, to, ExtremityType.SolidDiamond)
        }

        /**
         * Parse a subsetting relationship and create a link between the specific and general elements.
         * A different extremity type is used for redefinitions.
         * @param subsetting The subsetting relationship to parse.
         */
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

        /**
         * Parse a subclassification relationship and create links indicating specialization and generalization.
         * This method also adds relationship labels to the diagram's owner nodes.
         * @param subclassification The subclassification relationship to parse.
         */
        private fun parseSubclassification(subclassification: Subclassification) {
            val to = subclassification.general
            val from = subclassification.specific
            var ownerNode = nodeMap[to]
            if (ownerNode != null) {
                val name = from.declaredName
                if (name != null) {
                    (ownerNode.second as GeneralViewNotation).addFeatures(
                        "relationships",
                        mutableListOf(Pair(from.elementId, "specialized by $name"))
                    )
                }

            }
            ownerNode = nodeMap[from]
            if (ownerNode != null) {
                val name = to.declaredName
                if (name != null) {
                    (ownerNode.second as GeneralViewNotation).addFeatures(
                        "relationships",
                        mutableListOf(Pair(to.elementId, "specializes $name"))
                    )
                }
            }
            createLink(from, to, ExtremityType.Triangle)
        }

        /**
         * Parse a feature typing relationship and create a link indicating the relationship between the specific and general elements.
         * This method also handles conjugated port definitions, which are skipped during parsing.
         * @param featureTyping The feature typing relationship to parse.
         */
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
                    (ownerNode.second as GeneralViewNotation).addFeatures("relationships",
                        mutableListOf(Pair(from.elementId, "defines $name")))
                }

            }
            createLink(from, to, ExtremityType.TriangleWithTwoPoints)
        }

        /**
         * Create a link between two SysML elements, representing a relationship between them.
         * @param from The source element for the link.
         * @param to The target element for the link.
         * @param extremityType The type of extremity (e.g., arrow, triangle).
         * @param labelText Optional label for the link.
         * @param startText Optional start text for the link.
         * @param endText Optional end text for the link.
         */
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
            if (toNode != null && fromNode != null && toNode.first == fromNode.first) {
                val link = Link(fromNode.second, toNode.second, extremityType, labelText, startText, endText)
                toNode.first.elements.add(link)
            }
        }

        /**
         * Parse the owned related elements of an instance and add them to the inner diagram.
         * @param element The element to parse.
         * @param innerDiagram The diagram to add the parsed elements to.
         * @param compartmentType Optional compartment type for the element.
         */
        private fun parseOwnedRelatedElement(
            element: Element,
            innerDiagram: InnerDiagram,
            compartmentType: String? = null
        ) {
            when (element) {
                is AnnotatingElement -> parseAnnotatingElement(element)
                is Package -> parsePackage(element, innerDiagram)
                is Definition -> parseDefinition(element, innerDiagram,compartmentType)
                is Usage -> parseUsage(element, innerDiagram,compartmentType)
            }
        }

        /**
         * Parse the compartments of a usage element, including features, attributes, and other related elements.
         * @param element The usage element to parse compartments for.
         * @param givenCompartmentType Optional compartment type for the usage.
         */
        private fun parseAllCompartment(element: Usage, givenCompartmentType: String?=null){
            parseDefaultUsage(element,"features")
            parseDefaultUsage(element,"members")
            if (element is AllocationUsageImpl){
                parseConnectionUsage(element,"allocate")
                return
            }
            if (element is ConnectionUsageImpl){
                parseConnectionUsage(element,"connect")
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
            if (element is AttributeUsage) parseDefaultUsage(element,"attributes",givenCompartmentType)
            if (element is EnumerationUsage) parseDefaultUsage(element,"enums",givenCompartmentType)
            if (element is OccurrenceUsage) parseDefaultUsage(element,"occurrences",givenCompartmentType)
            if (element is OccurrenceUsage && element.isIndividual == true && element.portionKind == null) parseDefaultUsage(element, "individuals",givenCompartmentType)
            if (element is OccurrenceUsage && element.portionKind == PortionKind.TIMESLICE) parseDefaultUsage(element, "timeslices",givenCompartmentType)
            if (element is OccurrenceUsage && element.portionKind ==PortionKind.SNAPSHOT) parseDefaultUsage(element,"snapshots",givenCompartmentType)
            if (element is ItemUsage) parseDefaultUsage(element,"items",givenCompartmentType)
            if (element is PartUsage) parseDefaultUsage(element,"parts", givenCompartmentType)
            if (element is PortUsage) parseDefaultUsage(element,"ports", givenCompartmentType)
            if (element is PortUsage && element.isEnd == true) parseDefaultUsage(element,"ends",givenCompartmentType)
            if (element is ActionUsage) parseDefaultUsage(element,"actions",givenCompartmentType)
            if (element is PerformActionUsage) parseDefaultUsage(element,"perform actions",givenCompartmentType)
            if (element is StateUsage) parseDefaultUsage(element,"states",givenCompartmentType)
            if (element is ExhibitStateUsage) parseDefaultUsage(element,"exhibit states",givenCompartmentType)
            if (element is CalculationUsage) parseDefaultUsage(element,"cals",givenCompartmentType)
            if (element is ConstraintUsage) parseDefaultUsage(element,"constraints",givenCompartmentType)
            if (element is AssertConstraintUsage) parseDefaultUsage(element,"assert constraints",givenCompartmentType)
            if (element is RequirementUsage) parseDefaultUsage(element,"requirements",givenCompartmentType)
            if (element is SatisfyRequirementUsage) parseDefaultUsage(element,"satisfy requirements",givenCompartmentType)
            if (element is AnalysisCaseUsage) parseDefaultUsage(element,"analyses",givenCompartmentType)
            if (element is VerificationCaseUsage) parseDefaultUsage(element,"verifications",givenCompartmentType)
            if (element is ViewUsage) parseDefaultUsage(element,"views",givenCompartmentType)
            if (element is UseCaseUsage) parseDefaultUsage(element,"use cases",givenCompartmentType)
            if (element is RenderingUsage) parseDefaultUsage(element,"rendering",givenCompartmentType)
            if (element is IncludeUseCaseUsage) parseDefaultUsage(element,"include use cases",givenCompartmentType)
        }

        /**
         * Parse a usage element and add its features to the inner diagram.
         * This method handles relationships and compartments specific to the usage element.
         * @param element The usage element to parse.
         * @param innerDiagram The diagram to add the features to.
         * @param givenCompartmentType Optional compartment type for the usage.
         */
        private fun parseUsage(element: Usage, innerDiagram: InnerDiagram, givenCompartmentType: String?=null) {
            if(givenCompartmentType!=null){
                parseDefaultUsage(element,givenCompartmentType)
            }
            else{
                parseAllCompartment(element)
            }
            for (ownedRelationship in element.ownedRelationship) {
                when (ownedRelationship) {
                    is ActorMembership, is FramedConcernMembership, is MembershipExpose, is StakeholderMembership, is SubjectMembership, is ObjectiveMembership, is RequirementVerificationMembership, is RequirementConstraintMembership -> {
                        parseMembership2Compartment(ownedRelationship, innerDiagram)
                    }

                    is VariantMembership -> {
                        for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram, "variants")
                        }
                    }

                    is StateSubactionMembership -> {
                        for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                            parseStateSubactionMembership(
                                ownedRelatedElement,
                                ownedRelationship.kind
                            )
                        }
                    }

                    else -> {
                        for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                        }
                    }
                }
            }
        }

        /**
         * Parse the state subaction membership relationships for the given element and add actions to the diagram.
         * @param element The element related to state subaction.
         * @param kind The kind of state subaction.
         */
        private fun parseStateSubactionMembership(
            element: Element,
            kind: StateSubactionKind?
        ) {
            val ownerNode = nodeMap[element.owner] ?: return
            val name = getUsageFullName(element as Usage)
            val prefix = kind?.toString()?.lowercase() ?: ""
            (ownerNode.second as GeneralViewNotation).addFeatures(
                "actions", mutableListOf(Pair(element.elementId, "$prefix $name"))
            )
        }

        /**
         * Parse the flow connection usage and add its features to the diagram.
         * @param element The flow connection usage element to parse.
         * @param prefix The prefix for the flow connection.
         */
        private fun parseFlowConnectionUsage(element: Element, prefix: String) {
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    val name = getUsageFullName(element as Usage)
                    val elementId = element.elementId
                    when(element.ownedRelationship.size){
                        //connection of xx
                         1 ->{
                             val of = element.ownedRelationship[0].ownedRelatedElement[0].declaredName
                            (ownerNode.second as GeneralViewNotation).addFeatures(
                                ParseUtils.transElement2CompartmentName(element),
                                mutableListOf(Pair(elementId, "$prefix $name of $of"))
                            )
                        }
                        //connection from xx to xx
                        2 -> {
                            val from = getRelationshipName(element.ownedRelationship[0])
                            val to = getRelationshipName(element.ownedRelationship[1])
                            (ownerNode.second as GeneralViewNotation).addFeatures(
                                ParseUtils.transElement2CompartmentName(element),
                                mutableListOf(Pair(elementId, "$prefix $name from $from to $to"))
                            )
                        }
                        //connection of xx from xx to xx
                        3 -> {
                            val of = getRelationshipName(element.ownedRelationship[0])
                            val from = getRelationshipName(element.ownedRelationship[1])
                            val to = getRelationshipName(element.ownedRelationship[2])
                            (ownerNode.second as GeneralViewNotation).addFeatures(
                                ParseUtils.transElement2CompartmentName(element),
                                mutableListOf(Pair(elementId, "$prefix $name of $of from $from to $to"))
                            )
                        }
                    }
                }
            }
        }

        /**
         * Parse a connection usage and add its features to the diagram.
         * @param element The connection usage element to parse.
         * @param prefix The prefix for the connection.
         */
        private fun parseConnectionUsage(element: Element,prefix: String) {
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                val elementId = element.elementId
                if (ownerNode != null) {
                    val name = getUsageFullName(element as Usage)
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

        /**
         * Parse succession as usage and add its relationships to the diagram.
         * @param element The succession as usage element to parse.
         */
        private fun parseSuccessionAsUsage(element: Element) {
            parseElementRelationships(element, "first", "then")
        }

        /**
         * Parse relationships for elements and add them to the diagram with a given prefix and suffix.
         * @param element The element with relationships to parse.
         * @param prefix The prefix for the relationship.
         * @param suffix The suffix for the relationship.
         */
        private fun parseElementRelationships(element: Element, prefix: String, suffix: String) {
            if (element.owner != null) {
                val owner = element.owner
                val ownerNode = nodeMap[owner]
                if (ownerNode != null) {
                    val name = getUsageFullName(element as Usage)
                    if(element.ownedRelationship.size == 2){
                        val from = getRelationshipName(element.ownedRelationship[0])
                        val to = getRelationshipName(element.ownedRelationship[1])
                        (ownerNode.second as GeneralViewNotation).addFeatures(
                            ParseUtils.transElement2CompartmentName(element),
                            mutableListOf(Pair(element.elementId, "$name $prefix $from $suffix $to"))
                        )
                    }
                }
            }
        }

        /**
         * Retrieve the relationship name from a given relationship object.
         * @param relationship The relationship object to get the name from.
         * @return The name of the relationship.
         */
        private fun getRelationshipName(relationship: Relationship): String {
            if(relationship.qualifiedName != null) return relationship.qualifiedName!!
            if(relationship.ownedRelatedElement.isNotEmpty()) {
                return when (relationship.ownedRelatedElement[0]) {
                    is ItemFeature -> parseItemFeature(relationship.ownedRelatedElement[0] as ItemFeature)
                    is EventOccurrenceUsage -> parseOccurrenceUsage(relationship.ownedRelatedElement[0] as EventOccurrenceUsage)
                    is ReferenceUsage -> getUsageFullName(relationship.ownedRelatedElement[0] as ReferenceUsage)
                    is ItemFlowEnd -> parseItemFlowEnd(relationship.ownedRelatedElement[0] as ItemFlowEnd)
                    else -> "Noname"
                }
            }
            return "Noname"
        }

        /**
         * Parse event occurrence usage and return the relationship name.
         * @param eventOccurrenceUsage The event occurrence usage to parse.
         * @return The name of the event occurrence usage.
         */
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

        /**
         * Parse the item feature and return its name.
         * @param itemFeature The item feature to parse.
         * @return The name of the item feature.
         */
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

        /**
         * Parse the item flow end and return its name.
         * @param itemFlowEnd The item flow end to parse.
         * @return The name of the item flow end.
         */
        private fun parseItemFlowEnd(itemFlowEnd: ItemFlowEnd) : String {
            return when(itemFlowEnd.ownedRelationship.size) {
                1 -> getUsageFullName(itemFlowEnd.ownedRelationship[0].ownedRelatedElement[0] as Usage)
                2 -> {
                    val refName = getUsageFullName((itemFlowEnd.ownedRelationship[0] as ReferenceSubsetting).referencedFeature as Usage)
                    val baseName = getUsageFullName(itemFlowEnd.ownedRelationship[1].ownedRelatedElement[0] as Usage)
                    "$refName.$baseName"
                }
                else -> "Noname"
            }
        }

        /**
         * Parse a default usage and add it to the corresponding compartment in the diagram.
         * @param element The element representing the usage.
         * @param compartmentType The type of compartment for the usage.
         * @param givenCompartmentType Optional compartment type.
         */
        private fun parseDefaultUsage(element: Element, compartmentType: String, givenCompartmentType : String ?=null) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                val name = getUsageFullName(element as Usage)
                val elementId = element.elementId
                if (givenCompartmentType != null) {
                    (ownerNode.second as GeneralViewNotation).addFeatures(givenCompartmentType, mutableListOf(Pair(elementId, name)))
                } else {
                    (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, mutableListOf(Pair(elementId, name)))
                }

            }
        }

        /**
         * Get the suffix for the usage element based on whether it is ordered and unique.
         * This suffix will be appended to the name to indicate whether the usage is ordered and whether it is unique.
         * @param usage The usage element to analyze.
         * @return The suffix string indicating whether the usage is ordered and unique.
         */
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

        /**
         * Get the prefix for the usage element based on its direction.
         * The prefix will be "in", "out", or "inout" based on the direction specified.
         * @param usage The usage element to analyze.
         * @return The prefix string indicating the direction of the usage (in, out, or inout).
         */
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

        /**
         * Get the full name for the usage element, including its prefix, base name, and suffix.
         * This function also checks for any relationships like specialization that may affect the name.
         * @param usage The usage element to analyze.
         * @return The full name for the usage element, including prefix, base name, suffix, and any relevant chaining names.
         */
        private fun getUsageFullName(usage: Usage): String {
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
                        "$prefix$baseName$usageBounder$usageValue$chainingName$suffix"
                    }
                    else -> "UsageNoname"
                }
            }

            return prefix + baseName + usageBounder + usageValue + suffix
        }

        /**
         * Get the chaining name for the usage element based on its specialization.
         * The chaining name is derived from the relationships and features in the specialization.
         * @param usage The usage element.
         * @param specialization The specialization relationship affecting the usage.
         * @return The chaining name based on the specialization.
         */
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

        /**
         * Parse the usage value, which could be a literal value or a feature reference.
         * @param usage The usage element to parse.
         * @return The parsed value as a string.
         */
        private fun parseUsageValue(usage: Usage): String {
            for (element in usage.ownedRelationship) {
                if (element is FeatureValue) return parseFeatureValue(element)
            }
            return ""
        }

        /**
         * Parse the feature value and return the corresponding literal value.
         * @param element The feature value to parse.
         * @return The parsed feature value as a string.
         */
        private fun parseFeatureValue(element: FeatureValue): String {
            for (literal in element.ownedRelatedElement) {
                if (literal is LiteralExpression) return parseLiteral(literal)
            }
            return ""
        }

        /**
         * Parse the bounder for the usage element, typically indicating multiplicity.
         * @param element The usage element to parse.
         * @return The multiplicity range as a string.
         */
        private fun parseUsageBounder(element: Usage): String {
            for (subElement in element.ownedElement) {
                if (subElement is MultiplicityRange) {
                    return parseMultiplicityRange(subElement)
                }
            }
            return ""
        }

        /**
         * Parse the multiplicity range for a given element, including lower and upper bounds.
         * @param element The multiplicity range element to parse.
         * @return The multiplicity range formatted as a string (e.g., "1..*").
         */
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

        /**
         * Parse a feature reference expression and return the corresponding name of the member element.
         * @param element The feature reference expression to parse.
         * @return The name of the referenced feature.
         */
        private fun parseFeatureReferenceExpression(element: FeatureReferenceExpression): String? {
            return (element.ownedRelationship[0] as FeatureMembership).memberElement.declaredName
        }

        /**
         * Parse a literal expression and return the corresponding value as a string.
         * @param element The literal expression to parse.
         * @return The value of the literal expression.
         */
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

        /**
         * Parse a definition element and add it to the inner diagram.
         * @param element The definition element to parse.
         * @param innerDiagram The inner diagram to add the parsed elements to.
         */
        private fun parseDefinition(element: Definition, innerDiagram: InnerDiagram,stereo : String?=null) {
            if (element !is ConjugatedPortDefinition) {
                createNode(element, innerDiagram, stereo?.let { mutableListOf(it) })
            }
            for (ownedRelationship in element.ownedRelationship) {
                when (ownedRelationship) {
                    is ActorMembership, is FramedConcernMembership, is MembershipExpose, is StakeholderMembership, is SubjectMembership, is ObjectiveMembership, is RequirementVerificationMembership, is RequirementConstraintMembership -> {
                        parseMembership2Compartment(ownedRelationship, innerDiagram)
                    }

                    is VariantMembership -> {
                        for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                            if (ownedRelatedElement is EnumerationUsage) {
                                parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                            } else {
                                parseOwnedRelatedElement(ownedRelatedElement, innerDiagram, "variants")
                            }

                        }
                    }

                    is StateSubactionMembership -> {
                        for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                            parseStateSubactionMembership(
                                ownedRelatedElement,
                                ownedRelationship.kind
                            )
                        }
                    }

                    else -> {
                        for (ownedRelatedElement in ownedRelationship.ownedRelatedElement) {
                            parseOwnedRelatedElement(ownedRelatedElement, innerDiagram)
                        }
                    }
                }
            }
        }

        /**
         * Parse a package element and add its internal diagram to the given inner diagram.
         * This method processes the owned relationships of the package and adds each related element to the inner diagram.
         * @param element The package element to parse.
         * @param innerDiagram The inner diagram to which the parsed elements will be added.
         */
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

        /**
         * Parse an annotating element and handle its specific type.
         * This method determines the type of annotating element and calls the appropriate parsing method.
         * @param element The annotating element to parse (either a comment or textual representation).
         */
        private fun parseAnnotatingElement(element: AnnotatingElement) {
            when (element) {
                is Comment -> parseComment(element)
                is TextualRepresentation -> parseTextualRepresentation(element)
            }
        }

        /**
         * Parse a textual representation element and add its content to the corresponding compartment in the diagram.
         * This method processes the body of the textual representation, removes unnecessary characters, and adds it to the diagram.
         * @param element The textual representation element to parse.
         */
        private fun parseTextualRepresentation(element: TextualRepresentation) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                val body = element.body.replace("\t", "").replace("\r", "")
                    .replace("/*", "").replace("\\", "")
                    .replace("*/", "").split("\n").filter { o -> o.isNotEmpty() }.toMutableList()
                val compartmentType = ParseUtils.transElement2CompartmentName(element)
                (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, body.stream().map { o-> Pair(element.elementId, o) }.toList())
            }
        }

        /**
         * Parse a comment element and add its content to the corresponding compartment in the diagram.
         * This method processes the body of the comment, removes unnecessary characters, and adds it to the diagram.
         * @param element The comment element to parse.
         */
        private fun parseComment(element: Comment) {
            val owner = element.owner
            val ownerNode = nodeMap[owner]
            if (ownerNode != null) {
                val body = element.body.replace("\t", "").replace("\r", "")
                    .replace("/*", "").replace("\\", "")
                    .replace("*/", "").split("\n").filter { o -> o.isNotEmpty() }.toMutableList()
                val compartmentType = ParseUtils.transElement2CompartmentName(element)
                (ownerNode.second as GeneralViewNotation).addFeatures(compartmentType, body.stream().map { o-> Pair(element.elementId, o) }.toList())
            }
        }

        private fun createNode(element: Element, innerDiagram: InnerDiagram, stereoType: MutableList<String> ?= null) {
            val stereo = element::class.simpleName!!.substring(0, element::class.simpleName!!.length - 4)
            val stereos = ParseUtils.transClassNameToStereo(stereo)
            if (element is PortUsageImpl && element.isEnd == true) {
                stereos.add("end")
            }
            if (element is OccurrenceUsageImpl && element.portionKind == PortionKind.TIMESLICE){
                stereos.add("timeslice")
            }
            if (element is OccurrenceUsageImpl && element.portionKind == PortionKind.SNAPSHOT){
                stereos.add("snapshot")
            }
            if (stereoType != null) {
                for (type in stereoType){
                    stereos.add(type)
                }
            }
            if(element is Usage){
                val name = getUsageFullName(element)
                val useNode = GeneralViewNotation(stereos, name)
                innerDiagram.elements.add(useNode)
                nodeMap[element] = Pair(innerDiagram, useNode)
            }
            else{
                val name = ParseUtils.removeQuotation(element.declaredName)
                val defNode = GeneralViewNotation(stereos, name)
                innerDiagram.elements.add(defNode)
                nodeMap[element] = Pair(innerDiagram, defNode)
            }
        }
}