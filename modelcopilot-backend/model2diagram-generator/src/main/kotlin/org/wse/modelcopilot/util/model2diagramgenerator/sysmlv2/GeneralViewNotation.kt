package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Rectangle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompartmentWithFeatureNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.HeaderNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.config.FeatureContainConfig
import smetana.core.__ptr__
import java.awt.Color

/**
 * Represents a general view notation used in diagram generation.
 * This class defines a structured shape with a header and optional body sections, allowing for diagram creation.
 * It manages the inclusion of features, layout, and hierarchical relationships for the view notation.
 *
 * @param nameString The name of the node, can be null.
 * @param type The type of this view (currently unused/reserved)
 * @param isSimple Indicates whether the view is rendered in a simplified mode
 */
class GeneralViewNotation(
    nameString: String?,
    val type: String? = null,
    var isSimple: Boolean = false,
) : CompositeGraphicalElement() {
    // Stores stereotypes with special formatting (e.g., «stereo»)
    private val stereos: MutableList<String> = mutableListOf()

    // The header element displaying stereotypes and name
    private var header: HeaderNotation

    // Stores feature strings for each compartment type (e.g., properties, operations)
    // Each item is a pair of optional modifier and display string
    private var featureStrings: MutableMap<String, MutableList<Pair<String?, String>>> = mutableMapOf()

    // Stores graphical notations for each compartment to be rendered
    private var compartmentWithFeatureNotations: MutableMap<String, CompartmentWithFeatureNotation> = mutableMapOf()

    //Stereos strings
    private var stereosStringList: MutableList<String> = mutableListOf()

    // The name of the element; defaults to an empty string if null
    val name = when (nameString) {
        null -> ""
        else -> nameString
    }

    // Defines the containment hierarchy of features (used for nested display logic)
    private val keyHierarchy = FeatureContainConfig.containTree

    // Specifies which feature levels should be shown by default
    private val selectedLayers = FeatureContainConfig.defaultShowingFeatures

    companion object {
        private const val LEFT_GUILLEMET = '«'  // Unicode 171
        private const val RIGHT_GUILLEMET = '»' // Unicode 187
    }

    init {
        header = HeaderNotation(stereos, name)
        isSimple = false
        build()
    }

    constructor(stereosStringList: MutableList<String>, nameString: String?) : this(nameString) {
        this.stereosStringList = stereosStringList
        for (stereoString in stereosStringList) {
            stereos.add(LEFT_GUILLEMET + stereoString + RIGHT_GUILLEMET)
        }
    }

    /**
     * Configures the graphical position and dimensions of the notation.
     * Ensures that the notation properly adjusts based on header and body elements.
     * It calculates the total width and height for the notation, including any additional compartments.
     */
    private fun setPosition() {
        elements.clear()
        dimension.width = header.width
        dimension.height = header.height

        if (!isSimple) {
            for (body in compartmentWithFeatureNotations.values) {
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
            for (body in compartmentWithFeatureNotations.values) {
                body.setWidthAndYPos(dimension.width, header.height + ypos)
                elements.add(body)
                ypos += body.height
            }
        }
    }

    /**
     * Add features to the view notation. Features are added by compartment type.
     * @param compartmentType The type of compartment (e.g., "features", "members").
     * @param list A list of pairs, where each pair represents a feature's name and value.
     */
    fun addFeatures(compartmentType: String, list: MutableList<Pair<String?, String>>) {
        featureStrings.getOrPut(compartmentType) { mutableListOf() }.addAll(list)
    }

    /**
     * Builds the view notation by parsing the features and setting the graphical position.
     */
    override fun build() {
        buildFeatures()
        setPosition()
    }

    /**
     * Builds the feature notations for the notation. It filters and processes features before creating feature notations.
     */
    private fun buildFeatures() {
        val filteredFeatures = filterFeatures()
        compartmentWithFeatureNotations = filteredFeatures.mapNotNull { (compartmentString, pairs) ->
            val attributes = pairs.map { it.second }.toMutableList()
            if (attributes.isNotEmpty()) {
                compartmentString to CompartmentWithFeatureNotation(compartmentString, attributes)
            } else {
                null
            }
        }.toMap().toMutableMap()
    }

    /**
     * Filters the features based on the selected layers. Only the features from the selected layers are included.
     * @return A map of compartment types to filtered feature lists.
     */
    private fun filterFeatures(): MutableMap<String, MutableList<Pair<String?, String>>> {
        val filteredFeatureStrings = mutableMapOf<String, MutableList<Pair<String?, String>>>()

        for(layer in selectedLayers) {
            val filteredLayer = filterLayer(layer)
            if(filteredLayer.isNotEmpty()) {
                filteredFeatureStrings[layer] = filteredLayer
            }
        }

        return filteredFeatureStrings
    }

    /**
     * Filters a specific layer's features by excluding those that are found in any of its son layers.
     * @param layer The layer to filter.
     * @return A list of features for the layer that are not found in its son layers.
     */
    private fun filterLayer(layer: String): MutableList<Pair<String?, String>> {
        val sonLayers = getAllShowingSons(layer)
        val result = mutableListOf<Pair<String?, String>>()
        val unfilteredLayers = featureStrings[layer]
        if (unfilteredLayers != null) {
            for(unfiltered in unfilteredLayers) {
                if(!checkInSonLayers(unfiltered, sonLayers)) {
                    result.add(unfiltered)
                }
            }
        }
        return result
    }

    /**
     * Checks if a feature is present in any of its son layers.
     * @param feature The feature to check.
     * @param sonLayers The list of son layers to check against.
     * @return True if the feature exists in any son layer, otherwise false.
     */
    private fun checkInSonLayers(feature: Pair<String?, String>, sonLayers: MutableList<String>): Boolean {
        for(sonLayer in sonLayers) {
            val sonFeatures = featureStrings[sonLayer]
            if(!sonFeatures.isNullOrEmpty()) {
                for(sonFeature in sonFeatures) {
                    if(sonFeature.first.equals(feature.first)) {
                        return true
                    }
                }
            }
        }
        return false
    }

    /**
     * Recursively gets all son layers of a given layer that are part of the selected layers.
     * @param nameString The name of the layer to start from.
     * @return A list of son layers that should be displayed based on the selected layers.
     */
    private fun getAllShowingSons(nameString: String) : MutableList<String> {
        val sons = keyHierarchy[nameString]
        val result = mutableListOf<String>()
        if (sons != null) {
            result.addAll(sons)
            for(son in sons) {
                result.addAll(getAllShowingSons(son))
            }
        }
        return result.filter { o -> selectedLayers.contains(o) }.toMutableList()
    }
}

