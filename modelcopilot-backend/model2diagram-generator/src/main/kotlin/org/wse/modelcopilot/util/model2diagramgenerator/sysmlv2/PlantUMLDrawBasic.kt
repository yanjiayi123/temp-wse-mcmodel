package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import net.atmp.ImageBuilder
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
import net.sourceforge.plantuml.Scale
import net.sourceforge.plantuml.TitledDiagram
import net.sourceforge.plantuml.abel.Entity
import net.sourceforge.plantuml.abel.LeafType
import net.sourceforge.plantuml.dot.DotData
import net.sourceforge.plantuml.klimt.LineBreakStrategy
import net.sourceforge.plantuml.klimt.Shadowable
import net.sourceforge.plantuml.klimt.UStroke
import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.color.ColorType
import net.sourceforge.plantuml.klimt.color.HColor
import net.sourceforge.plantuml.klimt.color.HColorSimple
import net.sourceforge.plantuml.klimt.creole.CreoleContext
import net.sourceforge.plantuml.klimt.creole.CreoleMode
import net.sourceforge.plantuml.klimt.creole.Display
import net.sourceforge.plantuml.klimt.creole.Sheet
import net.sourceforge.plantuml.klimt.creole.SheetBlock1
import net.sourceforge.plantuml.klimt.creole.SheetBlock2
import net.sourceforge.plantuml.klimt.creole.StripeStyle
import net.sourceforge.plantuml.klimt.creole.StripeStyleType
import net.sourceforge.plantuml.klimt.creole.legacy.StripeSimple
import net.sourceforge.plantuml.klimt.drawing.UGraphic
import net.sourceforge.plantuml.klimt.drawing.svg.SvgOption
import net.sourceforge.plantuml.klimt.drawing.svg.UGraphicSvg
import net.sourceforge.plantuml.klimt.font.FontConfiguration
import net.sourceforge.plantuml.klimt.font.FontParam
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import net.sourceforge.plantuml.klimt.shape.CircledCharacter
import net.sourceforge.plantuml.klimt.shape.TextBlock
import net.sourceforge.plantuml.klimt.shape.TextBlockUtils
import net.sourceforge.plantuml.klimt.shape.UDrawable
import net.sourceforge.plantuml.klimt.shape.URectangle
import net.sourceforge.plantuml.skin.Pragma
import net.sourceforge.plantuml.skin.SkinParam
import net.sourceforge.plantuml.skin.SkinParamUtils
import net.sourceforge.plantuml.skin.UmlDiagramType
import net.sourceforge.plantuml.stereo.Stereotype
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft
import net.sourceforge.plantuml.style.ISkinParam
import net.sourceforge.plantuml.style.PName
import net.sourceforge.plantuml.style.Style
import net.sourceforge.plantuml.svek.EntityImageDegenerated
import net.sourceforge.plantuml.svek.GeneralImageBuilder
import net.sourceforge.plantuml.svek.IEntityImage
import net.sourceforge.plantuml.svek.image.EntityImageClass
import net.sourceforge.plantuml.text.SvgCharSizeHack

import java.awt.*
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream

object PlantUMLDrawBasic {
    @JvmStatic
    fun main(args: Array<String>) {
        val ug = createUGraphicSVG()
        val file = File("/Users/qingchen/Documents/WSE-ModelCopilot/modelcopilot-bankend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/sysmlv2/test.svg")
        val os: OutputStream = BufferedOutputStream(FileOutputStream(file))

        val uStroke = UStroke.withThickness(1.5)

        drawRect(ug,uStroke,88.0,80.0,20.0,"A","20",0.0,Color(-15198184),Color(255,255,255),2.5, 2.5)

        drawRect(ug,uStroke,88.0,35.0,0.0,"A","20",0.0,Color(-15198184),Color(255,255,255),2.5, 30.0)

        var uDrawable = getCircledCharacter()
        uDrawable.drawU(ug.apply(UTranslate(5.0, 5.0)))

        val sheet = Sheet(HorizontalAlignment.CENTER)
        val skinParam = SkinParam.create(UmlDiagramType.CLASS)
        val fontConfiguration = FontConfiguration.create(
            UFont.build("SansSerif", 0, 14),
            HColorSimple.create(Color(-15198184)),
            HColorSimple.create(Color(-15198184)),
            null,
            skinParam.tabSize
        )
        val stripeSimple = StripeSimple(
            fontConfiguration,
            StripeStyle(StripeStyleType.NORMAL, 0, '\u0000'),
            CreoleContext(),
            skinParam,
            CreoleMode.FULL_BUT_UNDERSCORE
        )

        var name = getText(sheet,"A",stripeSimple,"",0.0,0.0,0.0,uStroke)
        uDrawable = TextBlockUtils.withMargin(name, 3.0, 3.0, 0.0, 0.0)
        uDrawable.drawU(ug.apply(UTranslate(35.0, 5.0)))

        val sheet2 = Sheet(HorizontalAlignment.CENTER)
        val stripeSimple2 = StripeSimple(
            fontConfiguration,
            StripeStyle(StripeStyleType.NORMAL, 0, '\u0000'),
            CreoleContext(),
            skinParam,
            CreoleMode.FULL_BUT_UNDERSCORE
        )
        name = getText(sheet2,"Attribute B",stripeSimple2,"",0.0,0.0,0.0,uStroke)
        uDrawable = TextBlockUtils.withMargin(name, 3.0, 3.0, 0.0, 0.0)
        uDrawable.drawU(ug.apply(UTranslate(5.0, 40.0)))

        ug.flushUg()
        ug.writeToStream(os, null, 96)
        os.flush()
    }

    private fun createUGraphicSVG(): UGraphic {
        val fileFormatOption = FileFormatOption(FileFormat.SVG, false)
        val stringBounder = fileFormatOption.getDefaultStringBounder(SvgCharSizeHack.NO_HACK)
        val dim = XDimension2D(92.5, 68.0)
        val scaleFactor = 1.0
        val skinParam = SkinParam.create(UmlDiagramType.CLASS)

        val imageBuilder = ImageBuilder.imageBuilder(fileFormatOption)
        val hColor = HColorSimple.create(Color(255, 255, 255))

        var option = SvgOption.basic().withPreserveAspectRatio(imageBuilder.preserveAspectRatio)
        option = option.withMinDim(dim)
        option = option.withBackcolor(hColor)
        option = option.withScale(scaleFactor)
        option = option.withColorMapper(fileFormatOption.colorMapper)
        option = option.withLinkTarget(skinParam.svgLinkTarget)

        return UGraphicSvg.build(option, false, 0, stringBounder)
    }

    private fun getCircledCharacter(): TextBlock {
        val skinParam = SkinParam.create(UmlDiagramType.CLASS)
        val font = SkinParamUtils.getFont(skinParam, FontParam.CIRCLED_CHARACTER, null)

        val spotBorder = HColorSimple.create(Color(-15198184))
        val spotBackColor = HColorSimple.create(Color(-5385806))
        val fontColor = HColorSimple.create(Color(-15198184))

        return CircledCharacter('P',
            skinParam.circledCharacterRadius.toDouble(), font, spotBackColor, spotBorder, fontColor)
    }

    private fun drawRect(ug : UGraphic,uStroke : UStroke, width : Double,height : Double,round : Double,comment : String,codeLine : String,shadow : Double,borderColour: Color,backColour:Color,dx:Double,dy:Double) {

        val rect = URectangle.build(width, height).rounded(round)
            .withCommentAndCodeLine(comment, codeLine)
        val borderColor = HColorSimple.create(borderColour)
        val backcolor = HColorSimple.create(backColour)
        rect.setDeltaShadow(shadow)
        var appliedUg = ug.apply(borderColor)
        appliedUg = appliedUg.apply(backcolor.bg())
        appliedUg.apply(UTranslate(dx, dy)).apply(uStroke).draw(rect)
    }

    private fun getText(sheet:Sheet,text : String,stripeSimple: StripeSimple,lineBreakStrategyString: String,paddingNum:Double
    ,marginX1 : Double,marginX2: Double,uStroke : UStroke) : TextBlock {
        stripeSimple.analyzeAndAdd(text)
        sheet.add(stripeSimple)
        val lineBreakStrategy = LineBreakStrategy(lineBreakStrategyString)
        val padding = ClockwiseTopRightBottomLeft.same(paddingNum)
        var sheetBlock1 = SheetBlock1(sheet, lineBreakStrategy, padding, marginX1, marginX2)
        var name: TextBlock = SheetBlock2(sheetBlock1, sheetBlock1, uStroke)
        return name
    }
}
