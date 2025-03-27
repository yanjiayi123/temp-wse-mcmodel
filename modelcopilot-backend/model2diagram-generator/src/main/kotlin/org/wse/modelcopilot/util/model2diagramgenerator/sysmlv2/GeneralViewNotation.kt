package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Rectangle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style
import org.wse.modelcopilot.util.diagrambase.diagram.notation.FeatureNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.HeaderNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import java.awt.Color

/**
 * Represents a general view notation used in diagram generation.
 * This class defines a structured shape with a header and optional body sections.
 *
 * @param stereosStringList A list of stereotypes associated with the notation.
 * @param nameString The name of the notation (optional).
 */
class GeneralViewNotation(
    stereosStringList: MutableList<String>,
    nameString: String? = null,
) : CompositeGraphicalElement() {
    val stereos: MutableList<String> = mutableListOf()
    var header: HeaderNotation
    var type: String? = null
    var isSimple: Boolean
    private var featureStrings: MutableMap<String, MutableList<Pair<String?, String>>> = mutableMapOf()
    private var featureNotations: MutableMap<String, FeatureNotation> = mutableMapOf()
    val name = when (nameString) {
        null -> ""
        else -> nameString
    }

    init {
        for (stereoString in stereosStringList) {
            stereos.add(Char(171) + stereoString + Char(187))
        }
        header = HeaderNotation(stereos, name)
        isSimple = false
        build()
    }

    /**
     * Configures the graphical position and dimensions of the notation.
     * Ensures that the notation properly adjusts based on header and body elements.
     */
    private fun setPosition() {
        elements.clear()
        dimension.width = header.width
        dimension.height = header.height

        if (!isSimple) {
            for (body in featureNotations.values) {
                dimension.width = dimension.width.coerceAtLeast(body.width)
                dimension.height += body.height
            }
        }
        dimension.width += 8.0

        // Create the outer border of the notation
        val border = Rectangle(dimension.width, dimension.height, .0)
        border.style = Style(Color.BLACK, Color.WHITE)
        elements.add(border)

        // Set header dimensions and add it to the elements
        header.setWidthAndHeight(dimension.width, header.height)
        elements.add(header)

        // If not in simple mode, add body compartments
        if (!isSimple) {
            var ypos = 0.0
            for (body in featureNotations.values) {
                body.setWidthAndYPos(dimension.width, header.height + ypos)
                elements.add(body)
                ypos += body.height
            }
        }
    }

    fun addFeatures(compartmentType: String, list: MutableList<Pair<String?, String>>) {
        if (featureStrings[compartmentType] == null) featureStrings[compartmentType] = list
        else featureStrings[compartmentType]!!.addAll(list)
    }

    override fun build() {
        buildFeatures()
        setPosition()
    }

    private fun buildFeatures() {
        val filteredFeatures = filterFeatures()
//        val filteredFeatures = featureStrings
        featureNotations = filteredFeatures.mapNotNull { (compartmentString, pairs) ->
            val attributes = pairs.map { it.second }.toMutableList()
            if (attributes.isNotEmpty()) {
                compartmentString to FeatureNotation(compartmentString, attributes)
            } else {
                null
            }
        }.toMap().toMutableMap()
    }

    private fun filterFeatures(): MutableMap<String, MutableList<Pair<String?, String>>> {
        // 1. 定义 key 的树状包含关系
        val keyHierarchy = mapOf(
            "features" to listOf("members"),
            "members" to listOf("occurrences"),
            "occurrences" to listOf("actions"),
            "actions" to listOf("flows")
        )

        // 用户选择的层（示例：跳过 "occurrences"）
        val selectedLayers = setOf("members", "actions", "flows")

        fun filterLayers(
            currentKey: String,
            featureStrings: MutableMap<String, MutableList<Pair<String?, String>>>,
            selectedLayers: Set<String>,
            result: MutableMap<String, MutableList<Pair<String?, String>>>
        ) {
            val currentPairs = featureStrings[currentKey] ?: mutableListOf()
            val children = keyHierarchy[currentKey] ?: emptyList()

            // 递归处理子层
            val childIds = mutableSetOf<String?>()
            for (childKey in children) {
                filterLayers(childKey, featureStrings, selectedLayers, result)
                // 收集子层的 ID
                result[childKey]?.forEach { (id, _) -> childIds.add(id) }
            }

            // 如果当前层被选中，过滤掉子层已存在的 ID
            if (currentKey in selectedLayers) {
                val filteredPairs = mutableListOf<Pair<String?, String>>()
                for ((id, value) in currentPairs) {
                    if (id !in childIds) {
                        filteredPairs.add(id to value)
                    }
                }
                if (filteredPairs.isNotEmpty()) {
                    result[currentKey] = filteredPairs
                }
            }
        }

        // 初始化结果 Map
        val filteredFeatureStrings = mutableMapOf<String, MutableList<Pair<String?, String>>>()

        // 从根层开始过滤
        for (rootKey in keyHierarchy.keys) {
            filterLayers(rootKey, featureStrings, selectedLayers, filteredFeatureStrings)
        }

        return filteredFeatureStrings
    }
}

