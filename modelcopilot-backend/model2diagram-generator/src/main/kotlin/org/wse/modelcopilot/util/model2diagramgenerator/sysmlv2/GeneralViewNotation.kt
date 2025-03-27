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
    var featureStrings : MutableMap<String, MutableList<Pair<String?, String>>> = mutableMapOf()
    private var featureNotations: MutableMap<String, FeatureNotation> = mutableMapOf()
    val name = when(nameString) {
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
        if(featureStrings[compartmentType] == null) featureStrings[compartmentType] = list
        else featureStrings[compartmentType]!!.addAll(list)
    }

    override fun build() {
        buildFeatures()
        setPosition()
    }

    private fun buildFeatures() {
        featureNotations = featureStrings.mapValues { (compartmentString, pairs) ->
            val attributes = pairs.map { it.second }.toMutableList()
            FeatureNotation(compartmentString, attributes)
        }.toMutableMap()
    }
}

