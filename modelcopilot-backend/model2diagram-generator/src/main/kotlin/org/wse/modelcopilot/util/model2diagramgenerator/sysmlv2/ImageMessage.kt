package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

/**
 * The `ImageMessage` class holds the information related to the image generated
 * from a SysML v2 model. It contains the base64 encoded image data, the file path
 * where the image is saved, and the structure path for the image.
 *
 * @property imageData The base64 encoded string of the image.
 * @property imageFilePath The file path where the image is saved.
 * @property imageStruPath The structure path associated with the image.
 */
class ImageMessage (var imageData: String = "base64",
                    var imageFilePath: String = "path",
                    var imageStruPath: String = "structurePath",
                    var errorMessage: String? = null)