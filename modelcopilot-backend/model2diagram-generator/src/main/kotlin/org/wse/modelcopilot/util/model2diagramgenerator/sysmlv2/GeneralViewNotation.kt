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
 * @param bodies A list of feature notations representing compartments (optional).
 */
class GeneralViewNotation(
    stereosStringList: MutableList<String>,
    nameString: String? = null,
    var bodies: MutableList<FeatureNotation>? = null
) : CompositeGraphicalElement() {
    val stereos: MutableList<String> = mutableListOf()
    var header: HeaderNotation
    var type: String? = null
    var isSimple: Boolean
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
            if (bodies != null) {
                for (body in bodies!!) {
                    dimension.width = dimension.width.coerceAtLeast(body.width)
                    dimension.height += body.height
                }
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
            if (bodies != null) {
                for (body in bodies!!) {
                    body.setWidthAndYPos(dimension.width, header.height + ypos)
                    elements.add(body)
                    ypos += body.height
                }
            }
        }
    }

    /**
     * Adds a new feature compartment to the body sections.
     * If a compartment of the given type already exists, it appends attributes to it.
     * Otherwise, it creates a new feature notation and adds it to the list.
     *
     * @param compartmentType The type of the compartment.
     * @param list A list of attributes to be added to the compartment.
     */
    fun addBody(compartmentType: String, list: MutableList<String>) {
        if (bodies == null) {
            bodies = arrayListOf(FeatureNotation(compartmentType, list))
            setPosition()
        } else {
            val existingBody = bodies!!.find { it.compartmentString == compartmentType }
            if (existingBody != null) {
                // If a matching compartment exists, add attributes to it
                list.forEach { attribute -> existingBody.addAttribute(attribute) }
                setPosition()
            } else {
                // If no matching compartment is found, create and add a new one
                bodies!!.add(FeatureNotation(compartmentType, list))
                setPosition()
            }
        }
    }

    override fun build() {
        setPosition()
    }
}

