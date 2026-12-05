/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.tree.text;

import org.junit.jupiter.api.Test;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.HasCsvStringListTesting;
import walkingkooka.collect.list.HasTsvStringListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.collect.map.Maps;
import walkingkooka.color.Color;
import walkingkooka.net.header.HasContentTypeTesting;
import walkingkooka.props.Properties;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;
import walkingkooka.tree.json.patch.PatchableTesting;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class TextStyleTest implements PublicClassTesting<TextStyle>,
    HashCodeEqualsDefinedTesting2<TextStyle>,
    HasContentTypeTesting,
    HasCsvStringListTesting,
    HasTsvStringListTesting,
    HasTextTesting,
    HasTextStyleTesting,
    ParseStringTesting<TextStyle>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<TextStyle, JsonNodeMarshallContext>, TextStyle, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<TextStyle>,
    JsonNodeMarshallerUnmarshallerTesting<TextStyle, JsonNodeMarshallUnmarshallContext>,
    PatchableTesting<TextStyle>,
    ThrowableTesting,
    ToStringTesting {

    private final static TextStylePropertyName<?> PROPERTY1 = TextStylePropertyName.WORD_WRAP;

    private final static Object VALUE1 = WordWrap.BREAK_WORD;

    private final static TextStylePropertyName<?> PROPERTY2 = TextStylePropertyName.FONT_FAMILY;

    private final static Object VALUE2 = FontFamily.with("Times News Roman");

    private final static TextStyle TEXT_STYLE = TextStyle.EMPTY.setValues(
        Maps.of(
            PROPERTY1, VALUE1,
            PROPERTY2, VALUE2
        )
    );

    // isStyleClass.....................................................................................................

    @Test
    public void testIsStyleClassWithNull() {
        this.isStyleClassAndCheck(
            null,
            false
        );
    }

    @Test
    public void testIsStyleClassWithTextStyle() {
        this.isStyleClassAndCheck(
            TextStyle.class,
            true
        );
    }

    @Test
    public void testIsStyleClassWithTextStyleEmpty() {
        this.isStyleClassAndCheck(
            TextStyle.EMPTY.getClass(),
            true
        );
    }

    @Test
    public void testIsStyleClassWithTextStyleNotEmpty() {
        this.isStyleClassAndCheck(
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.BLACK
            ).getClass(),
            true
        );
    }

    private void isStyleClassAndCheck(final Class<?> klass,
                                      final boolean expected) {
        this.checkEquals(
            expected,
            TextStyle.isStyleClass(klass),
            () -> null != klass ? klass.getName() : null
        );
    }

    // fromStringLikeList...............................................................................................

    @Test
    public void testFromStringLikeListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> TextStyle.fromStringLikeList(null)
        );
    }

    @Test
    public void testFromStringLikeListWithMissingPropertyValueTokenFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> TextStyle.fromStringLikeList(
                    CsvStringList.parse("color,red,text-align")
                )
            ),
            "Missing value for \"text-align\""
        );
    }

    @Test
    public void testFromStringLikeListWithEmpty() {
        this.fromStringLikeListAndCheck(
            CsvStringList.EMPTY,
            TextStyle.EMPTY
        );
    }

    @Test
    public void testFromStringLikeListWithColor() {
        this.fromStringLikeListAndCheck(
            CsvStringList.parse("color,RED"),
            TextStyle.parse("color: RED")
        );
    }

    @Test
    public void testFromStringLikeListWithCsvStringListMany() {
        this.fromStringLikeListAndCheck(
            CsvStringList.parse("background-color,#123456,border-bottom-color,#222,border-bottom-style,DASHED,border-bottom-width,1px,border-collapse,COLLAPSE,border-spacing,5px,font-family,Times New Roman,font-kerning,NORMAL,font-size,10,font-stretch,EXPANDED,font-style,ITALIC,font-variant,SMALL_CAPS,hanging-punctuation,ALLOW_END,height,15px,hyphens,MANUAL,letter-spacing,2.5px,list-style-position,INSIDE,list-style-type,DECIMAL,opacity,transparent,overflow-wrap,NORMAL,overflow-x,HIDDEN,text-align,CENTER,text-decoration-line,LINE_THROUGH,text-decoration-style,DASHED,text-justify,INTER_CHARACTER,text-transform,CAPITALIZE,text-wrapping,CLIP,vertical-align,BOTTOM,visibility,HIDDEN,word-break,NORMAL,word-spacing,normal,word-wrap,BREAK_WORD,writing-mode,VERTICAL_LR"),
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.parse("#123456"))
                .set(TextStylePropertyName.BORDER_BOTTOM_COLOR, Color.parse("#222222"))
                .set(TextStylePropertyName.BORDER_BOTTOM_STYLE, BorderStyle.DASHED)
                .set(TextStylePropertyName.BORDER_BOTTOM_WIDTH, Length.pixel(1.0))
                .set(TextStylePropertyName.BORDER_COLLAPSE, BorderCollapse.COLLAPSE)
                .set(TextStylePropertyName.BORDER_SPACING, Length.pixel(5.0))
                .set(TextStylePropertyName.FONT_FAMILY, FontFamily.with("Times New Roman"))
                .set(TextStylePropertyName.FONT_KERNING, FontKerning.NORMAL)
                .set(TextStylePropertyName.FONT_SIZE, FontSize.with(10))
                .set(TextStylePropertyName.FONT_STRETCH, FontStretch.EXPANDED)
                .set(TextStylePropertyName.FONT_STYLE, FontStyle.ITALIC)
                .set(TextStylePropertyName.FONT_VARIANT, FontVariant.SMALL_CAPS)
                .set(TextStylePropertyName.HANGING_PUNCTUATION, HangingPunctuation.ALLOW_END)
                .set(TextStylePropertyName.HEIGHT, Length.pixel(15.0))
                .set(TextStylePropertyName.HYPHENS, Hyphens.MANUAL)
                .set(TextStylePropertyName.LETTER_SPACING, Length.pixel(2.5))
                .set(TextStylePropertyName.LIST_STYLE_POSITION, ListStylePosition.INSIDE)
                .set(TextStylePropertyName.LIST_STYLE_TYPE, ListStyleType.DECIMAL)
                .set(TextStylePropertyName.OPACITY, Opacity.TRANSPARENT)
                .set(TextStylePropertyName.OVERFLOW_WRAP, OverflowWrap.NORMAL)
                .set(TextStylePropertyName.OVERFLOW_X, Overflow.HIDDEN)
                .set(TextStylePropertyName.TEXT_ALIGN, TextAlign.CENTER)
                .set(TextStylePropertyName.TEXT_DECORATION_LINE, TextDecorationLine.LINE_THROUGH)
                .set(TextStylePropertyName.TEXT_DECORATION_STYLE, TextDecorationStyle.DASHED)
                .set(TextStylePropertyName.TEXT_JUSTIFY, TextJustify.INTER_CHARACTER)
                .set(TextStylePropertyName.TEXT_TRANSFORM, TextTransform.CAPITALIZE)
                .set(TextStylePropertyName.TEXT_WRAPPING, TextWrapping.CLIP)
                .set(TextStylePropertyName.VERTICAL_ALIGN, VerticalAlign.BOTTOM)
                .set(TextStylePropertyName.VISIBILITY, Visibility.HIDDEN)
                .set(TextStylePropertyName.WORD_BREAK, WordBreak.NORMAL)
                .set(TextStylePropertyName.WORD_SPACING, Length.normal())
                .set(TextStylePropertyName.WORD_WRAP, WordWrap.BREAK_WORD)
                .set(TextStylePropertyName.WRITING_MODE, WritingMode.VERTICAL_LR)
        );
    }

    @Test
    public void testFromStringLikeListWithTsvStringListMany() {
        this.fromStringLikeListAndCheck(
            TsvStringList.parse("background-color\t#123456\tborder-bottom-color\t#222\tborder-bottom-style\tDASHED\tborder-bottom-width\t1px\tborder-collapse\tCOLLAPSE\tborder-spacing\t5px\tfont-family\tTimes New Roman\tfont-kerning\tNORMAL\tfont-size\t10\tfont-stretch\tEXPANDED\tfont-style\tITALIC\tfont-variant\tSMALL_CAPS\thanging-punctuation\tALLOW_END\theight\t15px\thyphens\tMANUAL\tletter-spacing\t2.5px\tlist-style-position\tINSIDE\tlist-style-type\tDECIMAL\topacity\ttransparent\toverflow-wrap\tNORMAL\toverflow-x\tHIDDEN\ttext-align\tCENTER\ttext-decoration-line\tLINE_THROUGH\ttext-decoration-style\tDASHED\ttext-justify\tINTER_CHARACTER\ttext-transform\tCAPITALIZE\ttext-wrapping\tCLIP\tvertical-align\tBOTTOM\tvisibility\tHIDDEN\tword-break\tNORMAL\tword-spacing\tnormal\tword-wrap\tBREAK_WORD\twriting-mode\tVERTICAL_LR"),
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.parse("#123456"))
                .set(TextStylePropertyName.BORDER_BOTTOM_COLOR, Color.parse("#222222"))
                .set(TextStylePropertyName.BORDER_BOTTOM_STYLE, BorderStyle.DASHED)
                .set(TextStylePropertyName.BORDER_BOTTOM_WIDTH, Length.pixel(1.0))
                .set(TextStylePropertyName.BORDER_COLLAPSE, BorderCollapse.COLLAPSE)
                .set(TextStylePropertyName.BORDER_SPACING, Length.pixel(5.0))
                .set(TextStylePropertyName.FONT_FAMILY, FontFamily.with("Times New Roman"))
                .set(TextStylePropertyName.FONT_KERNING, FontKerning.NORMAL)
                .set(TextStylePropertyName.FONT_SIZE, FontSize.with(10))
                .set(TextStylePropertyName.FONT_STRETCH, FontStretch.EXPANDED)
                .set(TextStylePropertyName.FONT_STYLE, FontStyle.ITALIC)
                .set(TextStylePropertyName.FONT_VARIANT, FontVariant.SMALL_CAPS)
                .set(TextStylePropertyName.HANGING_PUNCTUATION, HangingPunctuation.ALLOW_END)
                .set(TextStylePropertyName.HEIGHT, Length.pixel(15.0))
                .set(TextStylePropertyName.HYPHENS, Hyphens.MANUAL)
                .set(TextStylePropertyName.LETTER_SPACING, Length.pixel(2.5))
                .set(TextStylePropertyName.LIST_STYLE_POSITION, ListStylePosition.INSIDE)
                .set(TextStylePropertyName.LIST_STYLE_TYPE, ListStyleType.DECIMAL)
                .set(TextStylePropertyName.OPACITY, Opacity.TRANSPARENT)
                .set(TextStylePropertyName.OVERFLOW_WRAP, OverflowWrap.NORMAL)
                .set(TextStylePropertyName.OVERFLOW_X, Overflow.HIDDEN)
                .set(TextStylePropertyName.TEXT_ALIGN, TextAlign.CENTER)
                .set(TextStylePropertyName.TEXT_DECORATION_LINE, TextDecorationLine.LINE_THROUGH)
                .set(TextStylePropertyName.TEXT_DECORATION_STYLE, TextDecorationStyle.DASHED)
                .set(TextStylePropertyName.TEXT_JUSTIFY, TextJustify.INTER_CHARACTER)
                .set(TextStylePropertyName.TEXT_TRANSFORM, TextTransform.CAPITALIZE)
                .set(TextStylePropertyName.TEXT_WRAPPING, TextWrapping.CLIP)
                .set(TextStylePropertyName.VERTICAL_ALIGN, VerticalAlign.BOTTOM)
                .set(TextStylePropertyName.VISIBILITY, Visibility.HIDDEN)
                .set(TextStylePropertyName.WORD_BREAK, WordBreak.NORMAL)
                .set(TextStylePropertyName.WORD_SPACING, Length.normal())
                .set(TextStylePropertyName.WORD_WRAP, WordWrap.BREAK_WORD)
                .set(TextStylePropertyName.WRITING_MODE, WritingMode.VERTICAL_LR)
        );
    }

    private void fromStringLikeListAndCheck(final StringLikeList stringLikeList, 
                                            final TextStyle expected) {
        this.checkEquals(
            expected,
            TextStyle.fromStringLikeList(stringLikeList)
        );
    }

    // value............................................................................................................

    @Test
    public void testValue() {
        final Map<TextStylePropertyName<?>, Object> map = Maps.sorted();
        map.put(PROPERTY1, VALUE1);
        map.put(PROPERTY2, VALUE2);

        final TextStyle textStyle = TextStyle.EMPTY.setValues(map);
        this.checkEquals(
            TextStylePropertiesMap.class,
            textStyle.value().getClass(),
            () -> "" + textStyle
        );
    }

    // setChildren......................................................................................................

    @Test
    public void testSetChildrenNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> TextStyle.EMPTY.setChildren(null)
        );
    }

    @Test
    public void testSetChildrenEmptyAndNoProperties() {
        final List<TextNode> children = TextStyleNode.NO_CHILDREN;

        this.setChildrenAndCheck(
            TextStyle.EMPTY,
            children,
            TextStyleNode.with(children, TextStylePropertiesMap.EMPTY)
        );
    }

    @Test
    public void testSetChildrenEmpty() {
        final TextStyle textStyle = this.TEXT_STYLE;
        final List<TextNode> children = TextStyleNode.NO_CHILDREN;

        this.setChildrenAndCheck(textStyle,
            children,
            TextNode.style(children)
                .setAttributes(textStyle.value()));
    }

    @Test
    public void testSetChildrenAndNoProperties() {
        final List<TextNode> children = this.children();

        this.setChildrenAndCheck(
            TextStyle.EMPTY,
            children,
            TextStyleNode.with(
                children,
                TextStylePropertiesMap.EMPTY
            )
        );
    }

    @Test
    public void testSetChildrenAndProperties() {
        final TextStyle textStyle = this.TEXT_STYLE;
        final List<TextNode> children = this.children();

        this.setChildrenAndCheck(
            textStyle,
            children,
            TextNode.style(children)
                .setAttributes(
                    textStyle.value()
                )
        );
    }

    private List<TextNode> children() {
        return Lists.of(
            TextNode.text("text-1a"),
            TextNode.text("text-1b"));
    }

    private void setChildrenAndCheck(final TextStyle properties,
                                     final List<TextNode> children,
                                     final TextNode textStyleNode) {
        this.checkEquals(
            textStyleNode,
            properties.setChildren(children),
            () -> properties + " setChildren " + children
        );
    }

    // getOrFail.........................................................................................................

    @Test
    public void testGetOrFail() {
        assertThrows(
            IllegalArgumentException.class,
            () -> this.createObject()
                .getOrFail(TextStylePropertyName.WIDTH)
        );
    }

    // setOrRemove......................................................................................................

    @Test
    public void testSetOrRemoveNonNullValue() {
        final TextStyle style = TextStyle.EMPTY
            .set(
                TextStylePropertyName.BACKGROUND_COLOR,
                Color.BLACK
            );
        this.setOrRemoveAndCheck(
            style,
            TextStylePropertyName.COLOR,
            Color.WHITE,
            style.set(
                TextStylePropertyName.COLOR,
                Color.WHITE
            )
        );
    }

    @Test
    public void testSetOrRemoveAllNullValue() {
        final TextStyle style = TextStyle.EMPTY
            .set(
                TextStylePropertyName.BACKGROUND_COLOR,
                Color.BLACK
            );

        this.setOrRemoveAndCheck(
            style,
            TextStylePropertyName.BACKGROUND_COLOR,
            null,
            style.remove(TextStylePropertyName.BACKGROUND_COLOR)
        );
    }

    @Test
    public void testSetOrRemoveNullValue() {
        final TextStyle style = TextStyle.EMPTY
            .set(
                TextStylePropertyName.BACKGROUND_COLOR,
                Color.BLACK
            );

        this.setOrRemoveAndCheck(
            style,
            TextStylePropertyName.BACKGROUND_COLOR,
            null,
            style.remove(TextStylePropertyName.BACKGROUND_COLOR)
        );
    }

    private <T> void setOrRemoveAndCheck(final TextStyle style,
                                         final TextStylePropertyName<T> name,
                                         final T value,
                                         final TextStyle expected) {
        this.checkEquals(
            expected,
            style.setOrRemove(name, value),
            () -> style + " setOrRemove " + name + " " + value
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringList() {
        this.csvStringListAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.parse("#123456"))
                .set(TextStylePropertyName.BORDER_BOTTOM_COLOR, Color.parse("#222222"))
                .set(TextStylePropertyName.BORDER_BOTTOM_STYLE, BorderStyle.DASHED)
                .set(TextStylePropertyName.BORDER_BOTTOM_WIDTH, Length.pixel(1.0))
                .set(TextStylePropertyName.BORDER_COLLAPSE, BorderCollapse.COLLAPSE)
                .set(TextStylePropertyName.BORDER_SPACING, Length.pixel(5.0))
                .set(TextStylePropertyName.FONT_FAMILY, FontFamily.with("Times New Roman"))
                .set(TextStylePropertyName.FONT_KERNING, FontKerning.NORMAL)
                .set(TextStylePropertyName.FONT_SIZE, FontSize.with(10))
                .set(TextStylePropertyName.FONT_STRETCH, FontStretch.EXPANDED)
                .set(TextStylePropertyName.FONT_STYLE, FontStyle.ITALIC)
                .set(TextStylePropertyName.FONT_VARIANT, FontVariant.SMALL_CAPS)
                .set(TextStylePropertyName.HANGING_PUNCTUATION, HangingPunctuation.ALLOW_END)
                .set(TextStylePropertyName.HEIGHT, Length.pixel(15.0))
                .set(TextStylePropertyName.HYPHENS, Hyphens.MANUAL)
                .set(TextStylePropertyName.LETTER_SPACING, Length.pixel(2.5))
                .set(TextStylePropertyName.LIST_STYLE_POSITION, ListStylePosition.INSIDE)
                .set(TextStylePropertyName.LIST_STYLE_TYPE, ListStyleType.DECIMAL)
                .set(TextStylePropertyName.OPACITY, Opacity.TRANSPARENT)
                .set(TextStylePropertyName.OVERFLOW_WRAP, OverflowWrap.NORMAL)
                .set(TextStylePropertyName.OVERFLOW_X, Overflow.HIDDEN)
                .set(TextStylePropertyName.TEXT_ALIGN, TextAlign.CENTER)
                .set(TextStylePropertyName.TEXT_DECORATION_LINE, TextDecorationLine.LINE_THROUGH)
                .set(TextStylePropertyName.TEXT_DECORATION_STYLE, TextDecorationStyle.DASHED)
                .set(TextStylePropertyName.TEXT_JUSTIFY, TextJustify.INTER_CHARACTER)
                .set(TextStylePropertyName.TEXT_TRANSFORM, TextTransform.CAPITALIZE)
                .set(TextStylePropertyName.TEXT_WRAPPING, TextWrapping.CLIP)
                .set(TextStylePropertyName.VERTICAL_ALIGN, VerticalAlign.BOTTOM)
                .set(TextStylePropertyName.VISIBILITY, Visibility.HIDDEN)
                .set(TextStylePropertyName.WORD_BREAK, WordBreak.NORMAL)
                .set(TextStylePropertyName.WORD_SPACING, Length.normal())
                .set(TextStylePropertyName.WORD_WRAP, WordWrap.BREAK_WORD)
                .set(TextStylePropertyName.WRITING_MODE, WritingMode.VERTICAL_LR),
            "background-color,#123456,border-bottom-color,#222,border-bottom-style,DASHED,border-bottom-width,1px,border-collapse,COLLAPSE,border-spacing,5px,font-family,Times New Roman,font-kerning,NORMAL,font-size,10,font-stretch,EXPANDED,font-style,ITALIC,font-variant,SMALL_CAPS,hanging-punctuation,ALLOW_END,height,15px,hyphens,MANUAL,letter-spacing,2.5px,list-style-position,INSIDE,list-style-type,DECIMAL,opacity,transparent,overflow-wrap,NORMAL,overflow-x,HIDDEN,text-align,CENTER,text-decoration-line,LINE_THROUGH,text-decoration-style,DASHED,text-justify,INTER_CHARACTER,text-transform,CAPITALIZE,text-wrapping,CLIP,vertical-align,BOTTOM,visibility,HIDDEN,word-break,NORMAL,word-spacing,normal,word-wrap,BREAK_WORD,writing-mode,VERTICAL_LR"
        );
    }

    // TasCsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        this.tsvStringListAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.parse("#123456"))
                .set(TextStylePropertyName.BORDER_BOTTOM_COLOR, Color.parse("#222222"))
                .set(TextStylePropertyName.BORDER_BOTTOM_STYLE, BorderStyle.DASHED)
                .set(TextStylePropertyName.BORDER_BOTTOM_WIDTH, Length.pixel(1.0))
                .set(TextStylePropertyName.BORDER_COLLAPSE, BorderCollapse.COLLAPSE)
                .set(TextStylePropertyName.BORDER_SPACING, Length.pixel(5.0))
                .set(TextStylePropertyName.FONT_FAMILY, FontFamily.with("Times New Roman"))
                .set(TextStylePropertyName.FONT_KERNING, FontKerning.NORMAL)
                .set(TextStylePropertyName.FONT_SIZE, FontSize.with(10))
                .set(TextStylePropertyName.FONT_STRETCH, FontStretch.EXPANDED)
                .set(TextStylePropertyName.FONT_STYLE, FontStyle.ITALIC)
                .set(TextStylePropertyName.FONT_VARIANT, FontVariant.SMALL_CAPS)
                .set(TextStylePropertyName.HANGING_PUNCTUATION, HangingPunctuation.ALLOW_END)
                .set(TextStylePropertyName.HEIGHT, Length.pixel(15.0))
                .set(TextStylePropertyName.HYPHENS, Hyphens.MANUAL)
                .set(TextStylePropertyName.LETTER_SPACING, Length.pixel(2.5))
                .set(TextStylePropertyName.LIST_STYLE_POSITION, ListStylePosition.INSIDE)
                .set(TextStylePropertyName.LIST_STYLE_TYPE, ListStyleType.DECIMAL)
                .set(TextStylePropertyName.OPACITY, Opacity.TRANSPARENT)
                .set(TextStylePropertyName.OVERFLOW_WRAP, OverflowWrap.NORMAL)
                .set(TextStylePropertyName.OVERFLOW_X, Overflow.HIDDEN)
                .set(TextStylePropertyName.TEXT_ALIGN, TextAlign.CENTER)
                .set(TextStylePropertyName.TEXT_DECORATION_LINE, TextDecorationLine.LINE_THROUGH)
                .set(TextStylePropertyName.TEXT_DECORATION_STYLE, TextDecorationStyle.DASHED)
                .set(TextStylePropertyName.TEXT_JUSTIFY, TextJustify.INTER_CHARACTER)
                .set(TextStylePropertyName.TEXT_TRANSFORM, TextTransform.CAPITALIZE)
                .set(TextStylePropertyName.TEXT_WRAPPING, TextWrapping.CLIP)
                .set(TextStylePropertyName.VERTICAL_ALIGN, VerticalAlign.BOTTOM)
                .set(TextStylePropertyName.VISIBILITY, Visibility.HIDDEN)
                .set(TextStylePropertyName.WORD_BREAK, WordBreak.NORMAL)
                .set(TextStylePropertyName.WORD_SPACING, Length.normal())
                .set(TextStylePropertyName.WORD_WRAP, WordWrap.BREAK_WORD)
                .set(TextStylePropertyName.WRITING_MODE, WritingMode.VERTICAL_LR),
            "background-color\t#123456\tborder-bottom-color\t#222\tborder-bottom-style\tDASHED\tborder-bottom-width\t1px\tborder-collapse\tCOLLAPSE\tborder-spacing\t5px\tfont-family\tTimes New Roman\tfont-kerning\tNORMAL\tfont-size\t10\tfont-stretch\tEXPANDED\tfont-style\tITALIC\tfont-variant\tSMALL_CAPS\thanging-punctuation\tALLOW_END\theight\t15px\thyphens\tMANUAL\tletter-spacing\t2.5px\tlist-style-position\tINSIDE\tlist-style-type\tDECIMAL\topacity\ttransparent\toverflow-wrap\tNORMAL\toverflow-x\tHIDDEN\ttext-align\tCENTER\ttext-decoration-line\tLINE_THROUGH\ttext-decoration-style\tDASHED\ttext-justify\tINTER_CHARACTER\ttext-transform\tCAPITALIZE\ttext-wrapping\tCLIP\tvertical-align\tBOTTOM\tvisibility\tHIDDEN\tword-break\tNORMAL\tword-spacing\tnormal\tword-wrap\tBREAK_WORD\twriting-mode\tVERTICAL_LR"
        );
    }

    // patch............................................................................................................

    @Test
    public void testPatchJsonNull() {
        this.patchAndCheck(
            TextStyle.EMPTY,
            JsonNode.nullNode()
        );
    }

    @Test
    public void testPatchJsonNull2() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.COLOR,
                    Color.BLACK
                ),
            JsonNode.nullNode(),
            TextStyle.EMPTY
        );
    }

    @Test
    public void testPatchEmptyObject() {
        this.patchAndCheck(
            TextStyle.EMPTY,
            JsonNode.object()
        );
    }

    @Test
    public void testPatchEmptyObject2() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.COLOR,
                    Color.BLACK
                ),
            JsonNode.object()
        );
    }

    @Test
    public void testPatchBorderColor() {
        final TextStyle style = TextStyle.EMPTY.set(
            TextStylePropertyName.TEXT_ALIGN,
            TextAlign.LEFT
        );

        final Color color = Color.WHITE;

        this.patchAndCheck(
            style,
            TextStylePropertyName.BORDER_COLOR.stylePatch(color),
            style.setValues(
                Maps.of(
                    TextStylePropertyName.BORDER_TOP_COLOR, color,
                    TextStylePropertyName.BORDER_LEFT_COLOR, color,
                    TextStylePropertyName.BORDER_RIGHT_COLOR, color,
                    TextStylePropertyName.BORDER_BOTTOM_COLOR, color
                )
            )
        );
    }

    @Test
    public void testPatchAll() {
        final TextStyle style = TextStyle.EMPTY.set(
            TextStylePropertyName.TEXT_ALIGN,
            TextAlign.RIGHT
        );

        this.patchAndCheck(
            TextStyle.parse("text-align: LEFT;"),
            TextStylePropertyName.ALL.stylePatch(style),
            style
        );
    }

    @Test
    public void testPatchRemoveUnknownProperty() {
        this.patchAndCheck(
            TextStyle.EMPTY,
            JsonNode.object()
                .setNull(
                    JsonPropertyName.with(
                        TextStylePropertyName.COLOR.value()
                    )
                )
        );
    }

    @Test
    public void testPatchRemoveUnknownProperty2() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.BLACK),
            JsonNode.object()
                .setNull(
                    JsonPropertyName.with(
                        TextStylePropertyName.COLOR.value()
                    )
                )
        );
    }

    @Test
    public void testPatchRemoveProperty() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.BLACK),
            JsonNode.object()
                .setNull(
                    JsonPropertyName.with(
                        TextStylePropertyName.BACKGROUND_COLOR.value()
                    )
                ),
            TextStyle.EMPTY
        );
    }

    @Test
    public void testPatchRemovePropertyAll() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.BLACK),
            JsonNode.object()
                .setNull(
                    JsonPropertyName.with(
                        TextStylePropertyName.ALL.value()
                    )
                ),
            TextStyle.EMPTY
        );
    }

    @Test
    public void testPatchRemovePropertyAllManyValues() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.BLACK)
                .set(TextStylePropertyName.COLOR, Color.WHITE),
            JsonNode.object()
                .setNull(
                    JsonPropertyName.with(
                        TextStylePropertyName.ALL.value()
                    )
                ),
            TextStyle.EMPTY
        );
    }

    @Test
    public void testPatchRemovePropertyEnum() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.TEXT_ALIGN, TextAlign.RIGHT),
            JsonNode.object()
                .setNull(
                    JsonPropertyName.with(
                        TextStylePropertyName.TEXT_ALIGN.value()
                    )
                ),
            TextStyle.EMPTY
        );
    }

    @Test
    public void testPatchSetProperty() {
        this.patchAndCheck(
            TextStyle.EMPTY,
            JsonNode.object()
                .set(
                    JsonPropertyName.with(
                        TextStylePropertyName.COLOR.value()
                    ),
                    JSON_NODE_MARSHALL_CONTEXT.marshall(Color.BLACK)
                ),
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.COLOR,
                    Color.BLACK
                )
        );
    }

    @Test
    public void testPatchSetProperty2() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.BACKGROUND_COLOR,
                    Color.BLACK
                ),
            JsonNode.object()
                .set(
                    JsonPropertyName.with(
                        TextStylePropertyName.COLOR.value()
                    ),
                    JSON_NODE_MARSHALL_CONTEXT.marshall(Color.BLACK)
                ),
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.BLACK)
                .set(TextStylePropertyName.COLOR, Color.BLACK)
        );
    }

    @Test
    public void testPatchReplaceProperty() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.COLOR, Color.BLACK),
            JsonNode.object()
                .set(
                    JsonPropertyName.with(
                        TextStylePropertyName.COLOR.value()
                    ),
                    JSON_NODE_MARSHALL_CONTEXT.marshall(Color.WHITE)
                ),
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.COLOR,
                    Color.WHITE
                )
        );
    }

    @Test
    public void testPatchSetReplaceAndRemove() {
        this.patchAndCheck(
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.BLACK)
                .set(TextStylePropertyName.COLOR, Color.BLACK)
                .set(TextStylePropertyName.WORD_WRAP, WordWrap.BREAK_WORD),
            JsonNode.object()
                .set(JsonPropertyName.with(TextStylePropertyName.BACKGROUND_COLOR.value()), JSON_NODE_MARSHALL_CONTEXT.marshall(Color.WHITE))
                .set(JsonPropertyName.with(TextStylePropertyName.COLOR.value()), JsonNode.nullNode()),
            TextStyle.EMPTY
                .set(TextStylePropertyName.BACKGROUND_COLOR, Color.WHITE)
                .set(TextStylePropertyName.WORD_WRAP, WordWrap.BREAK_WORD)
        );
    }

    @Override
    public TextStyle createPatchable() {
        return this.createObject();
    }

    @Override
    public JsonNode createPatch() {
        return JsonNode.object();
    }

    @Override
    public JsonNodeUnmarshallContext createPatchContext() {
        return JSON_NODE_UNMARSHALL_CONTEXT;
    }

    // text..............................................................................................................

    @Test
    public void testTextEmpty() {
        this.textAndCheck(
            TextStyle.EMPTY,
            ""
        );
    }

    @Test
    public void testTextStringValueWithoutSpaces() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.FONT_FAMILY,
                    FontFamily.with("Banana")
                ),
            "font-family: Banana"
        );
    }

    @Test
    public void testTextStringValueWithSpaces() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.FONT_FAMILY,
                    FontFamily.with("Times New Roman")
                ),
            "font-family: \"Times New Roman\""
        );
    }

    @Test
    public void testTextBorderBottomStyleEnum() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.BORDER_BOTTOM_STYLE,
                    BorderStyle.DOTTED
                ),
            "border-bottom-style: DOTTED"
        );
    }

    @Test
    public void testTextBorderBottomWidth() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.BORDER_BOTTOM_WIDTH,
                    Length.pixel(12.5)
                ),
            "border-bottom-width: 12.5px"
        );
    }

    @Test
    public void testTextBorderColor() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.BORDER_COLOR,
                    Color.BLACK
                ),
            "border-bottom-color: black; border-left-color: black; border-right-color: black; border-top-color: black"
        );
    }

    @Test
    public void testTextColor() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.COLOR,
                    Color.parse("#123456")
                ),
            "color: #123456"
        );
    }

    @Test
    public void testTextFontSize() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.FONT_SIZE,
                    FontSize.with(123)
                ),
            "font-size: 123"
        );
    }

    @Test
    public void testTextOverflowWrap() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.OVERFLOW_WRAP,
                    OverflowWrap.BREAK_WORD
                ),
            "overflow-wrap: BREAK_WORD"
        );
    }

    @Test
    public void testText() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.TEXT,
                    "has-no-spaces"
                ),
            "text: has-no-spaces"
        );
    }

    @Test
    public void testTextIncludesSpacesRequiresQuotes() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.TEXT,
                    "has spaces"
                ),
            "text: \"has spaces\""
        );
    }

    @Test
    public void testTextFontVariantSmallCaps() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.FONT_VARIANT,
                    FontVariant.SMALL_CAPS
                ),
            "font-variant: SMALL_CAPS"
        );
    }

    @Test
    public void testTextOverflowClip() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.TEXT_OVERFLOW,
                    TextOverflow.CLIP
                ),
            "text-overflow: CLIP"
        );
    }

    @Test
    public void testTextOverflowEllipsis() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.TEXT_OVERFLOW,
                    TextOverflow.ELLIPSIS
                ),
            "text-overflow: ELLIPSIS"
        );
    }

    @Test
    public void testTextOverflowString() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.TEXT_OVERFLOW,
                    TextOverflow.string("Hello")
                ),
            "text-overflow: \"Hello\""
        );
    }

    @Test
    public void testTextSeveralProperties() {
        this.textAndCheck(
            TextStyle.EMPTY
                .set(
                    TextStylePropertyName.BORDER_TOP_COLOR,
                    Color.parse("#123456")
                ).set(
                    TextStylePropertyName.BORDER_TOP_STYLE,
                    BorderStyle.DOTTED
                ).set(
                    TextStylePropertyName.BORDER_TOP_WIDTH,
                    Length.pixel(123.0)
                ),
            "border-top-color: #123456; border-top-style: DOTTED; border-top-width: 123px"
        );
    }

    @Test
    public void testTextCached() {
        final TextStyle style = TextStyle.EMPTY
            .set(
                TextStylePropertyName.TEXT,
                "has-no-spaces"
            );
        assertSame(
            style.text(),
            style.text()
        );
    }

    // parseString......................................................................................................

    @Override
    public void testParseStringEmptyFails() {
        throw new UnsupportedOperationException();
    }

    @Test
    public void testParseToStringFails() {
        final TextStyle style = TextStyle.EMPTY.set(
            TextStylePropertyName.TEXT_ALIGN,
            TextAlign.LEFT
        );
        this.parseStringInvalidCharacterFails(
            style.toString(),
            '{'
        );
    }

    @Test
    public void testParseStringEmpty() {
        this.parseStringAndCheck(
            "",
            TextStyle.EMPTY
        );
    }

    @Test
    public void testParseInvalidEntryFails() {
        this.parseStringInvalidCharacterFails(
            "color=white",
            '='
        );
    }

    @Test
    public void testParseInvalidEntryFails2() {
        this.parseStringInvalidCharacterFails(
            "color: white;text-align=left",
            '='
        );
    }

    @Test
    public void testParseBorder() {
        this.parseStringAndCheck(
            "border: BLACK SOLID 1px",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BORDER,
                Border.parse("BLACK SOLID 1px")
            )
        );
    }

    @Test
    public void testParseBorderBottom() {
        this.parseStringAndCheck(
            "border-bottom: BLACK SOLID 1px",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BORDER_BOTTOM,
                BoxEdge.BOTTOM.setBorder(
                    Optional.of(
                        Color.BLACK
                    ),
                    Optional.of(
                        BorderStyle.SOLID
                    ),
                    Optional.of(
                        Length.pixel(1.0)
                    )
                )
            )
        );
    }

    @Test
    public void testParseColorInvalidCharacterFails() {
        this.parseStringFails(
            "color: #123XYZ",
            new IllegalArgumentException("Invalid rgb \"#123XYZ\"")
        );
    }

    @Test
    public void testParseColorHash6() {
        this.parseStringAndCheck(
            "color: #123456",
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            )
        );
    }

    @Test
    public void testParseColorRgbWithSpaces() {
        final String text = "rgb(214, 122, 127)";

        this.parseStringAndCheck(
            "color: " + text,
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.parse(text)
            )
        );
    }

    @Test
    public void testParseColorRgbWithSpacesSeparator() {
        final String text = "rgb(214, 122, 127)";

        this.parseStringAndCheck(
            "color: " + text + ";",
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.parse(text)
            )
        );
    }

    @Test
    public void testParseEnumTextAlignFail() {
        this.parseStringFails(
            "text-align: BAD",
            new IllegalArgumentException("Unknown value \"BAD\"")
        );
    }

    @Test
    public void testParseEnumTextAlign() {
        this.parseStringAndCheck(
            "text-align: LEFT",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            )
        );
    }

    @Test
    public void testParseFontFamilyCourier() {
        this.parseStringAndCheck(
            "font-family: Courier",
            TextStyle.EMPTY.set(
                TextStylePropertyName.FONT_FAMILY,
                FontFamily.with("Courier")
            )
        );
    }

    @Test
    public void testParseFontFamilyNameWithSpaces() {
        this.parseStringAndCheck(
            "font-family: Times New Roman",
            TextStyle.EMPTY.set(
                TextStylePropertyName.FONT_FAMILY,
                FontFamily.with("Times New Roman")
            )
        );
    }

    @Test
    public void testParseFontFamilyQuoted() {
        this.parseStringAndCheck(
            "font-family: \"Hello 123\"",
            TextStyle.EMPTY.set(
                TextStylePropertyName.FONT_FAMILY,
                FontFamily.with("Hello 123")
            )
        );
    }

    @Test
    public void testParseFontFamilyUnquoted() {
        this.parseStringAndCheck(
            "font-family: Hello",
            TextStyle.EMPTY.set(
                TextStylePropertyName.FONT_FAMILY,
                FontFamily.with("Hello")
            )
        );
    }

    @Test
    public void testParseFontSize() {
        this.parseStringAndCheck(
            "font-size: 123",
            TextStyle.EMPTY.set(
                TextStylePropertyName.FONT_SIZE,
                FontSize.with(123)
            )
        );
    }

    @Test
    public void testParseNoneLengthPixelLengthWithNone() {
        this.parseStringAndCheck(
            "border-top-width: none",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BORDER_TOP_WIDTH,
                Length.none()
            )
        );
    }

    @Test
    public void testParseNoneLengthPixelLengthWithPixels() {
        this.parseStringAndCheck(
            "border-top-width: 12px",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BORDER_TOP_WIDTH,
                Length.pixel(12.0)
            )
        );
    }

    @Test
    public void testParseNoneLengthNumberLengthPixelLengthWithNone() {
        this.parseStringAndCheck(
            "tab-size: none",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TAB_SIZE,
                Length.none()
            )
        );
    }

    @Test
    public void testParseNoneLengthNumberLengthPixelLengthWithNumber() {
        this.parseStringAndCheck(
            "tab-size: 12",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TAB_SIZE,
                Length.number(12.0)
            )
        );
    }

    @Test
    public void testParseNoneLengthNumberLengthPixelLengthWithPixels() {
        this.parseStringAndCheck(
            "tab-size: 12px",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TAB_SIZE,
                Length.pixel(12.0)
            )
        );
    }

    @Test
    public void testParseNoneLengthNormalLengthPixelLengthWithNoneFails() {
        this.parseStringFails(
            "word-spacing: none",
            new IllegalArgumentException("Invalid \"word-spacing\" expected NormalLength | PixelLength but got NoneLength")
        );
    }

    @Test
    public void testParseNoneLengthNormalLengthPixelLengthWithNumberFails() {
        this.parseStringFails(
            "word-spacing: 12",
            new IllegalArgumentException("Invalid \"word-spacing\" expected NormalLength | PixelLength but got NumberLength")
        );
    }

    @Test
    public void testParseNoneLengthNormalLengthPixelLengthWithPixels() {
        this.parseStringAndCheck(
            "word-spacing: 12px",
            TextStyle.EMPTY.set(
                TextStylePropertyName.WORD_SPACING,
                Length.pixel(12.0)
            )
        );
    }

    @Test
    public void testParseOpacityOpaque() {
        this.parseStringAndCheck(
            "opacity: opaque",
            TextStyle.EMPTY.set(
                TextStylePropertyName.OPACITY,
                Opacity.OPAQUE
            )
        );
    }

    @Test
    public void testParseOpacityNumber() {
        this.parseStringAndCheck(
            "opacity: 0.25",
            TextStyle.EMPTY.set(
                TextStylePropertyName.OPACITY,
                Opacity.with(0.25)
            )
        );
    }

    @Test
    public void testParseQuotedText() {
        this.parseStringAndCheck(
            "text: \"Hello 123\"",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT,
                "Hello 123"
            )
        );
    }

    @Test
    public void testParseTextOverflowClip() {
        this.parseStringAndCheck(
            "text-overflow: clip",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT_OVERFLOW,
                TextOverflow.CLIP
            )
        );
    }

    @Test
    public void testParseTextOverflowString() {
        this.parseStringAndCheck(
            "text-overflow: \"Hello 123\"",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT_OVERFLOW,
                TextOverflow.string("Hello 123")
            )
        );
    }

    @Test
    public void testParseSeveralProperties() {
        this.parseStringAndCheck(
            "text: \"Hello\"; color: #123456",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT,
                "Hello"
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            )
        );
    }

    @Test
    public void testParseSeveralProperties2() {
        this.parseStringAndCheck(
            "text: \"Hello\"; color: #123456; text-align: LEFT",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT,
                "Hello"
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            ).set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            )
        );
    }

    @Test
    public void testParseSeveralPropertiesFontFamilyWithSpaces() {
        this.parseStringAndCheck(
            "font-family: Times New Roman; color: #123456; text-align: LEFT",
            TextStyle.EMPTY.set(
                TextStylePropertyName.FONT_FAMILY,
                FontFamily.with("Times New Roman")
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            ).set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            )
        );
    }

    @Test
    public void testParseSeveralPropertiesCR() {
        this.parseStringAndCheck(
            "text: \"Hello\";\rcolor: #123456;\rtext-align: LEFT\r",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT,
                "Hello"
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            ).set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            )
        );
    }

    @Test
    public void testParseSeveralPropertiesCRNL() {
        this.parseStringAndCheck(
            "text: \"Hello\";\r\ncolor: #123456;\r\ntext-align: LEFT\r\n",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT,
                "Hello"
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            ).set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            )
        );
    }

    @Test
    public void testParseSeveralPropertiesNL() {
        this.parseStringAndCheck(
            "text: \"Hello\";\ncolor: #123456;\ntext-align: LEFT\n",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT,
                "Hello"
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            ).set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            )
        );
    }

    @Test
    public void testParseAndTextRoundtrip() {
        final TextStyle textStyle = TextStyle.EMPTY.set(
            TextStylePropertyName.COLOR,
            Color.parse("#123456")
        ).set(
            TextStylePropertyName.BACKGROUND_COLOR,
            Color.parse("#123456").toHsl()
        ).set(
            TextStylePropertyName.TEXT_ALIGN,
            TextAlign.LEFT
        ).set(
            TextStylePropertyName.FONT_FAMILY,
            FontFamily.with("Hello 123")
        ).set(
            TextStylePropertyName.FONT_SIZE,
            FontSize.with(1234)
        ).set(
            TextStylePropertyName.FONT_WEIGHT,
            FontWeight.BOLD
        ).set(
            TextStylePropertyName.WIDTH,
            Length.parse("12.5")
        ).set(
            TextStylePropertyName.BORDER_TOP_WIDTH,
            Length.pixel(456.0)
        ).set(
            TextStylePropertyName.OPACITY,
            Opacity.with(0.25)
        ).set(
            TextStylePropertyName.TEXT_OVERFLOW,
            TextOverflow.CLIP
        );

        this.parseStringAndCheck(
            textStyle.text(),
            textStyle
        );
    }

    @Test
    public void testParseWidthLengthNoneLowerCase() {
        this.parseStringAndCheck(
            "width: none",
            TextStyle.EMPTY.set(
                TextStylePropertyName.WIDTH,
                Length.none()
            )
        );
    }

    @Test
    public void testParseWidthLengthNoneUpperCase() {
        this.parseStringAndCheck(
            "width: NONE",
            TextStyle.EMPTY.set(
                TextStylePropertyName.WIDTH,
                Length.none()
            )
        );
    }

    @Test
    public void testParseWordSpacingLengthNormalLowerCase() {
        this.parseStringAndCheck(
            "word-spacing: normal",
            TextStyle.EMPTY.set(
                TextStylePropertyName.WORD_SPACING,
                Length.normal()
            )
        );
    }

    @Test
    public void testParseWordSpacingLengthNormalUpperCase() {
        this.parseStringAndCheck(
            "word-spacing: NORMAL",
            TextStyle.EMPTY.set(
                TextStylePropertyName.WORD_SPACING,
                Length.normal()
            )
        );
    }

    @Test
    public void testParseWordSpacingLengthPixelsLowerCase() {
        this.parseStringAndCheck(
            "word-spacing: 12.5px",
            TextStyle.EMPTY.set(
                TextStylePropertyName.WORD_SPACING,
                Length.pixel(12.5)
            )
        );
    }

    @Test
    public void testParseWordSpacingLengthPixelsUpperCase() {
        this.parseStringAndCheck(
            "word-spacing: 12.5PX",
            TextStyle.EMPTY.set(
                TextStylePropertyName.WORD_SPACING,
                Length.pixel(12.5)
            )
        );
    }

    @Override
    public TextStyle parseString(final String text) {
        return TextStyle.parse(text);
    }

    // hashCode/equals..................................................................................................

    @Override
    public TextStyle createObject() {
        return TEXT_STYLE;
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        final Map<TextStylePropertyName<?>, Object> map = Maps.sorted();
        map.put(PROPERTY1, VALUE1);
        map.put(PROPERTY2, VALUE2);

        this.toStringAndCheck(
            TextStyle.EMPTY.setValues(map),
            map.toString()
        );
    }

    @Test
    public void testToStringWithRgbColorProperty() {
        this.toStringAndCheck(
            TextStyle.EMPTY.setValues(
                Maps.of(
                    TextStylePropertyName.COLOR,
                    Color.parse("#123456")
                )
            ),
            "{color=#123456}"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshallUnmarshallAllPropertyTypes() {
        final TextStyle style = TextStyle.EMPTY
            .set(TextStylePropertyName.BACKGROUND_COLOR, Color.parse("#123456"))
            .set(TextStylePropertyName.BORDER_BOTTOM_COLOR, Color.parse("#222222"))
            .set(TextStylePropertyName.BORDER_BOTTOM_STYLE, BorderStyle.DASHED)
            .set(TextStylePropertyName.BORDER_BOTTOM_WIDTH, Length.pixel(1.0))
            .set(TextStylePropertyName.BORDER_COLLAPSE, BorderCollapse.COLLAPSE)
            .set(TextStylePropertyName.BORDER_SPACING, Length.pixel(5.0))
            .set(TextStylePropertyName.FONT_FAMILY, FontFamily.with("Times New Roman"))
            .set(TextStylePropertyName.FONT_KERNING, FontKerning.NORMAL)
            .set(TextStylePropertyName.FONT_SIZE, FontSize.with(10))
            .set(TextStylePropertyName.FONT_STRETCH, FontStretch.EXPANDED)
            .set(TextStylePropertyName.FONT_STYLE, FontStyle.ITALIC)
            .set(TextStylePropertyName.FONT_VARIANT, FontVariant.SMALL_CAPS)
            .set(TextStylePropertyName.HANGING_PUNCTUATION, HangingPunctuation.ALLOW_END)
            .set(TextStylePropertyName.HEIGHT, Length.pixel(15.0))
            .set(TextStylePropertyName.HYPHENS, Hyphens.MANUAL)
            .set(TextStylePropertyName.LETTER_SPACING, Length.pixel(2.5))
            .set(TextStylePropertyName.LIST_STYLE_POSITION, ListStylePosition.INSIDE)
            .set(TextStylePropertyName.LIST_STYLE_TYPE, ListStyleType.DECIMAL)
            .set(TextStylePropertyName.OPACITY, Opacity.TRANSPARENT)
            .set(TextStylePropertyName.OVERFLOW_WRAP, OverflowWrap.NORMAL)
            .set(TextStylePropertyName.OVERFLOW_X, Overflow.HIDDEN)
            .set(TextStylePropertyName.TEXT_ALIGN, TextAlign.CENTER)
            .set(TextStylePropertyName.TEXT_DECORATION_LINE, TextDecorationLine.LINE_THROUGH)
            .set(TextStylePropertyName.TEXT_DECORATION_STYLE, TextDecorationStyle.DASHED)
            .set(TextStylePropertyName.TEXT_JUSTIFY, TextJustify.INTER_CHARACTER)
            .set(TextStylePropertyName.TEXT_TRANSFORM, TextTransform.CAPITALIZE)
            .set(TextStylePropertyName.TEXT_WRAPPING, TextWrapping.CLIP)
            .set(TextStylePropertyName.VERTICAL_ALIGN, VerticalAlign.BOTTOM)
            .set(TextStylePropertyName.VISIBILITY, Visibility.HIDDEN)
            .set(TextStylePropertyName.WORD_BREAK, WordBreak.NORMAL)
            .set(TextStylePropertyName.WORD_SPACING, Length.normal())
            .set(TextStylePropertyName.WORD_WRAP, WordWrap.BREAK_WORD)
            .set(TextStylePropertyName.WRITING_MODE, WritingMode.VERTICAL_LR);

        this.marshallUnmarshallTwiceAndCheck(style);
    }

    @Test
    public void testUnmarshallEmptyJsonString() {
        assertSame(
            TextStyle.EMPTY,
            TextStyle.unmarshall(
                JsonNode.string(""),
                this.createPatchContext()
            )
        );
    }

    @Override
    public JsonNodeMarshaller<TextStyle, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final TextStyle textStyle,
                final JsonNodeMarshallContext context) -> context.marshall(textStyle);
    }

    @Override
    public TextStyle unmarshall(final JsonNode from,
                                final JsonNodeUnmarshallContext context) {
        return TextStyle.unmarshall(from, context);
    }

    @Override
    public TextStyle createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<TextStyle> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HasTextStyle.....................................................................................................

    @Test
    public void testTextStyle() {
        final TextStyle textStyle = this.TEXT_STYLE;

        assertSame(
            textStyle,
            textStyle.textStyle()
        );
    }

    // fromProperties...................................................................................................

    @Test
    public void testFromPropertiesWithNull() {
        assertThrows(
            NullPointerException.class,
            () -> TextStyle.fromProperties(null)
        );
    }

    @Test
    public void testFromPropertiesWithEmpty() {
        this.fromPropertiesAndCheck(
            Properties.EMPTY,
            TextStyle.EMPTY
        );
    }

    @Test
    public void testFromPropertiesWithColor() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.COLOR,
            Color.WHITE
        );
    }

    @Test
    public void testFromPropertiesWithEnum() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.BORDER_COLLAPSE,
            BorderCollapse.COLLAPSE
        );
    }

    @Test
    public void testFromPropertiesWithFontFamily() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.FONT_FAMILY,
            FontFamily.with("Times New Roman")
        );
    }

    @Test
    public void testFromPropertiesWithFontSize() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.FONT_SIZE,
            FontSize.with(10)
        );
    }

    @Test
    public void testFromPropertiesWithFontWeight() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.FONT_WEIGHT,
            FontWeight.with(10)
        );
    }

    @Test
    public void testFromPropertiesWithLengthNone() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.BORDER_TOP_WIDTH,
            Length.none()
        );
    }

    @Test
    public void testFromPropertiesWithLengthNormal() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.WORD_SPACING,
            Length.normal()
        );
    }

    @Test
    public void testFromPropertiesWithLengthPixels() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.BORDER_TOP_WIDTH,
            Length.pixel(123.5)
        );
    }

    @Test
    public void testFromPropertiesWithOpacity() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.OPACITY,
            Opacity.with(0.25)
        );
    }

    @Test
    public void testFromPropertiesWithOpacityOpaque() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.OPACITY,
            Opacity.OPAQUE
        );
    }

    @Test
    public void testFromPropertiesWithOpacityTransparent() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.OPACITY,
            Opacity.TRANSPARENT
        );
    }

    @Test
    public void testFromPropertiesWithTextOverflowClip() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.TEXT_OVERFLOW,
            TextOverflow.CLIP
        );
    }

    @Test
    public void testFromPropertiesWithTextOverflowEllipsis() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.TEXT_OVERFLOW,
            TextOverflow.ELLIPSIS
        );
    }

    @Test
    public void testFromPropertiesWithTextOverflowString() {
        this.fromPropertiesAndCheck2(
            TextStylePropertyName.TEXT_OVERFLOW,
            TextOverflow.string("Hello World")
        );
    }

    private <T> void fromPropertiesAndCheck2(final TextStylePropertyName<T> name,
                                             final T value) {
        this.fromPropertiesAndCheck(
            Properties.EMPTY.set(
                name.propertiesPath,
                value.toString()
            ),
            TextStyle.EMPTY.set(
                name,
                value
            )
        );
    }

    @Test
    public void testFromPropertiesWithNotEmpty() {
        this.fromPropertiesAndCheck(
            "color=white\n" +
                "text-align=LEFT\n",
            TextStyleNonEmpty.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.WHITE
            ).set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            ).text()
        );
    }

    @Test
    public void testFromPropertiesWithNotEmpty2() {
        this.fromPropertiesAndCheck(
            "border-bottom-color=white\n" +
                "border-bottom-style=DASHED\n" +
                "border-bottom-width=34px\n" +
                "border-left-color=white\n" +
                "border-left-style=DASHED\n" +
                "border-left-width=34px\n" +
                "border-right-color=white\n" +
                "border-right-style=DASHED\n" +
                "border-right-width=34px\n" +
                "border-top-color=white\n" +
                "border-top-style=DASHED\n" +
                "border-top-width=34px",
            TextStyleNonEmpty.EMPTY.setBorder(
                Optional.of(
                    BoxEdge.ALL.setBorder(
                        Optional.of(Color.WHITE),
                        Optional.of(BorderStyle.DASHED),
                        Optional.of(
                            Length.pixel(34.0)
                        )
                    )
                )
            ).text()
        );
    }

    private void fromPropertiesAndCheck(final String properties,
                                        final String expected) {
        this.fromPropertiesAndCheck(
            Properties.parse(properties),
            TextStyle.parse(expected)
        );
    }

    private void fromPropertiesAndCheck(final Properties properties,
                                        final TextStyle expected) {
        this.checkEquals(
            expected,
            TextStyle.fromProperties(properties),
            properties::toString
        );
    }

    // setMargin........................................................................................................

    @Test
    public void testSetMarginWithEmpty() {
        final TextStyle style = TextStyle.EMPTY;

        this.setMarginAndCheck(
            style,
            Optional.empty(),
            style
        );
    }

    @Test
    public void testSetMarginWithEmpty2() {
        final TextStyle style = TextStyle.EMPTY.set(
            TextStylePropertyName.COLOR,
            Color.BLACK
        );

        this.setMarginAndCheck(
            style.set(
                TextStylePropertyName.MARGIN,
                BoxEdge.ALL.setMargin(
                    Optional.of(
                        Length.pixel(1.0)
                    )
                )
            ),
            Optional.empty(),
            style
        );
    }

    @Test
    public void testSetMarginWithNotEmpty() {
        final TextStyle style = TextStyle.EMPTY.set(
            TextStylePropertyName.COLOR,
            Color.BLACK
        );
        final Length<?> length = Length.pixel(2.0);

        this.setMarginAndCheck(
            style,
            BoxEdge.ALL.setMargin(
                Optional.of(length)
            ),
            style.set(
                TextStylePropertyName.MARGIN_TOP,
                length
            ).set(
                TextStylePropertyName.MARGIN_RIGHT,
                length
            ).set(
                TextStylePropertyName.MARGIN_BOTTOM,
                length
            ).set(
                TextStylePropertyName.MARGIN_LEFT,
                length
            )
        );
    }

    private void setMarginAndCheck(final TextStyle style,
                                   final Margin margin,
                                   final TextStyle expected) {
        this.setMarginAndCheck(
            style,
            Optional.of(margin),
            expected
        );
    }

    private void setMarginAndCheck(final TextStyle style,
                                   final Optional<Margin> margin,
                                   final TextStyle expected) {
        this.checkEquals(
            expected,
            style.setMargin(margin),
            () -> style + " setMargin " + margin
        );
    }

    // setPadding.......................................................................................................

    @Test
    public void testSetPaddingWithEmpty() {
        final TextStyle style = TextStyle.EMPTY;

        this.setPaddingAndCheck(
            style,
            Optional.empty(),
            style
        );
    }

    @Test
    public void testSetPaddingWithEmpty2() {
        final TextStyle style = TextStyle.EMPTY.set(
            TextStylePropertyName.COLOR,
            Color.BLACK
        );

        this.setPaddingAndCheck(
            style.set(
                TextStylePropertyName.PADDING,
                BoxEdge.ALL.setPadding(
                    Optional.of(
                        Length.pixel(1.0)
                    )
                )
            ),
            Optional.empty(),
            style
        );
    }

    @Test
    public void testSetPaddingWithNotEmpty() {
        final TextStyle style = TextStyle.EMPTY.set(
            TextStylePropertyName.COLOR,
            Color.BLACK
        );
        final Length<?> length = Length.pixel(2.0);

        this.setPaddingAndCheck(
            style,
            BoxEdge.ALL.setPadding(
                Optional.of(length)
            ),
            style.set(
                TextStylePropertyName.PADDING_TOP,
                length
            ).set(
                TextStylePropertyName.PADDING_RIGHT,
                length
            ).set(
                TextStylePropertyName.PADDING_BOTTOM,
                length
            ).set(
                TextStylePropertyName.PADDING_LEFT,
                length
            )
        );
    }

    private void setPaddingAndCheck(final TextStyle style,
                                    final Padding padding,
                                    final TextStyle expected) {
        this.setPaddingAndCheck(
            style,
            Optional.of(padding),
            expected
        );
    }

    private void setPaddingAndCheck(final TextStyle style,
                                    final Optional<Padding> padding,
                                    final TextStyle expected) {
        this.checkEquals(
            expected,
            style.setPadding(padding),
            () -> style + " setPadding " + padding
        );
    }

    // HasContentType...................................................................................................

    @Test
    public void testContentType() {
        this.contentTypeAndCheck(
            this.createObject(),
            "application/json+walkingkooka.tree.text.TextStyle"
        );
    }

    // patch............................................................................................................

    @Test
    public void testTextStylePatchAndPatch() {
        final TextStyle before = TextStyle.parse("color: BLACK; text-align: LEFT");
        final TextStyle patch = TextStyle.parse("text-align: RIGHT");

        this.patchAndCheck(
            before,
            patch.textStylePatch(JSON_NODE_MARSHALL_CONTEXT),
            before.merge(patch)
        );
    }

    // class............................................................................................................

    @Override
    public Class<TextStyle> type() {
        return TextStyle.class;
    }
}
