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
import walkingkooka.CanBeEmptyTesting;
import walkingkooka.Cast;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.map.Maps;
import walkingkooka.color.Color;
import walkingkooka.props.HasPropertiesTesting;
import walkingkooka.reflect.PackagePrivateClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class TextStyleTestCase<T extends TextStyle> implements PackagePrivateClassTesting<TextStyle>,
    HasTextTesting,
    StyleableTesting2<TextStyle>,
    CanBeEmptyTesting,
    HasPropertiesTesting,
    HashCodeEqualsDefinedTesting2<TextStyle>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<TextStyle, JsonNodeMarshallContext>, TextStyle, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<TextStyle>,
    JsonNodeMarshallerUnmarshallerTesting<TextStyle, JsonNodeMarshallUnmarshallContext>,
    ThrowableTesting,
    ToStringTesting,
    TreePrintableTesting {

    final static List<TextNode> CHILDREN = Lists.of(
        TextNode.text("a1"),
        TextNode.text("b2")
    );

    TextStyleTestCase() {
        super();
    }

    // isEmpty...........................................................................................................

    @Test
    public final void testIsEmpty() {
        final TextStyle textStyle = this.createObject();

        this.isEmptyAndCheck(
            textStyle,
            textStyle.value().isEmpty()
        );
    }

    // setValues........................................................................................................

    @Test
    public final void testSetValuesWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject().setValues(null)
        );
    }

    @Test
    public final void testSetValuesWithAllFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.ALL,
            TextStyle.EMPTY
        );
    }

    @Test
    public final void testSetValuesWithBorderFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.BORDER,
            BoxEdge.ALL.parseBorder("")
        );
    }

    @Test
    public final void testSetValuesWithBorderBottomFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.BORDER_BOTTOM,
            BoxEdge.BOTTOM.parseBorder("")
        );
    }

    @Test
    public final void testSetValuesWithBorderLeftFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.BORDER_LEFT,
            BoxEdge.LEFT.parseBorder("")
        );
    }

    @Test
    public final void testSetValuesWithBorderColorFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.BORDER_COLOR,
            Color.BLACK
        );
    }

    @Test
    public final void testSetValuesWithBorderStyleFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.BORDER_STYLE,
            BorderStyle.SOLID
        );
    }

    @Test
    public final void testSetValuesWithBorderWidthFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.BORDER_WIDTH,
            Length.none()
        );
    }

    @Test
    public final void testSetValuesWithMarginFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.MARGIN,
            Margin.parse("")
        );
    }

    @Test
    public final void testSetValuesWithPaddingFails() {
        this.setValuesWithInvalidPropertyNameFails(
            TextStylePropertyName.PADDING,
            Padding.parse("")
        );
    }

    private <T> void setValuesWithInvalidPropertyNameFails(final TextStylePropertyName<T> name,
                                                           final T value) {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createObject()
                .setValues(
                    Maps.of(
                        name,
                        value
                    )
                )
        );
        this.getMessageAndCheck(
            thrown,
            name.invalidTextStylePropertyNameException()
                .getMessage()
        );
    }

    @Test
    public final void testSetValuesWithInvalidValueFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createObject()
                .setValues(
                    Maps.of(
                        TextStylePropertyName.BACKGROUND_COLOR,
                        "hello"
                    )
                )
        );
        this.getMessageAndCheck(
            thrown,
            "Invalid \"background-color\" expected Color but got String"
        );
    }

    @Test
    public final void testSetValuesSame() {
        final TextStyle textStyle = this.createObject();
        assertSame(
            textStyle,
            textStyle.setValues(
                textStyle.value()
            )
        );
    }

    @Test
    public final void testSetValuesDifferent() {
        final TextStyle before = this.createObject();


        final Map<TextStylePropertyName<?>, Object> newValues = Maps.of(
            TextStylePropertyName.COLOR,
            Color.parse("#234")
        );

        final Map<TextStylePropertyName<?>, Object> expected = Maps.sorted();
        expected.putAll(before.value());
        expected.putAll(
            newValues
        );

        this.setValuesAndCheck(
            before,
            expected,
            TextStyle.EMPTY.setValues(
                expected
            )
        );
    }

    final void setValuesAndCheck(final TextStyle textStyle,
                                 final Map<TextStylePropertyName<?>, Object> values,
                                 final TextStyle expected) {
        this.checkEquals(
            expected,
            textStyle.setValues(values),
            () -> textStyle + " setValues " + values
        );
    }

    // merge............................................................................................................

    @Test
    public final void testMergeNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .merge(null)
        );
    }

    @Test
    public final void testMergeEmpty() {
        final TextStyle textStyle = this.createObject();
        final TextStyle empty = TextStyle.EMPTY;
        assertSame(
            textStyle,
            textStyle.merge(empty),
            () -> textStyle + " merge EMPTY"
        );
    }

    final void mergeAndCheck(final TextStyle textStyle,
                             final TextStyle other,
                             final TextStyle expected) {
        final TextStyle merged = textStyle.merge(other);

        this.checkEquals(
            expected,
            merged,
            () -> textStyle + " merge " + other
        );

        final Map<TextStylePropertyName<?>, Object> mergedMap = Maps.sorted();
        mergedMap.putAll(textStyle.value());
        mergedMap.putAll(other.value());

        this.checkEquals(
            mergedMap.size(),
            merged.value()
                .size(),
            merged::toString
        );

        this.checkEquals(
            mergedMap,
            merged.value(),
            merged::toString
        );
    }

    // replace..........................................................................................................

    @Test
    public final void testReplaceNullTextNodeFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .replace(null)
        );
    }

    final void replaceAndCheck(final TextStyle textStyle,
                               final TextNode textNode) {
        assertSame(
            textNode,
            textStyle.replace(textNode),
            () -> textStyle + " replace " + textNode
        );
    }

    final void replaceAndCheck(final TextStyle textStyle,
                               final TextNode textNode,
                               final TextNode expected) {
        final TextNode actual = textStyle.replace(textNode);
        this.checkEquals(
            expected,
            actual,
            () -> textStyle + " replace " + textNode + "\nEXPECTED.root\n" + expected.root() + "\nACTUAL.root\n" + actual.root() + '\n'
        );
    }

    // get..............................................................................................................

    @Test
    public final void testGetNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .get(null)
        );
    }

    @Test
    public final void testGetUnknown() {
        this.getAndCheck(
            this.createObject(),
            TextStylePropertyName.HYPHENS
        );
    }

    final <TT> void getAndCheck(final TextStyle textStyle,
                                final TextStylePropertyName<TT> propertyName) {
        this.getAndCheck(
            textStyle,
            propertyName,
            Optional.empty()
        );
    }

    final <TT> void getAndCheck(final TextStyle textStyle,
                                final TextStylePropertyName<TT> propertyName,
                                final TT value) {
        this.getAndCheck(
            textStyle,
            propertyName,
            Optional.of(value)
        );
    }

    final <TT> void getAndCheck(final TextStyle textStyle,
                                final TextStylePropertyName<TT> propertyName,
                                final Optional<TT> value) {
        this.checkEquals(
            value,
            textStyle.get(propertyName),
            () -> textStyle + " get " + propertyName
        );
    }

    // set..............................................................................................................

    @Test
    public final void testSetInvalidPropertyValueFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> {
                final TextStylePropertyName<?> propertyName = TextStylePropertyName.FONT_FAMILY;
                this.createObject()
                    .set(
                        propertyName,
                        Cast.to("invalid")
                    );
            }
        );
    }

    @Test
    public final void testSetAllFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> {
                final TextStylePropertyName<?> propertyName = TextStylePropertyName.ALL;
                this.createObject()
                    .set(
                        propertyName,
                        Cast.to("Invalid")
                    );
            }
        );
    }

    // remove...........................................................................................................

    @Test
    public final void testRemoveNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .remove(null)
        );
    }

    @Test
    public final void testRemoveUnknown() {
        final TextStyle textStyle = this.createObject();
        assertSame(
            textStyle,
            textStyle.remove(TextStylePropertyName.HYPHENS)
        );
    }

    // setBorder........................................................................................................

    @Test
    public final void testSetBorderWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .setBorder(null)
        );
    }

    final void setBorderAndCheck(final TextStyle textStyle,
                                 final Border border) {
        this.setBorderAndCheck(
            textStyle,
            Optional.of(border),
            textStyle
        );
    }

    final void setBorderAndCheck(final TextStyle textStyle,
                                 final Optional<Border> border) {
        this.setBorderAndCheck(
            textStyle,
            border,
            textStyle
        );
    }

    final void setBorderAndCheck(final TextStyle textStyle,
                                 final TextStyle expected) {
        this.setBorderAndCheck(
            textStyle,
            Optional.empty(),
            expected
        );
    }

    final void setBorderAndCheck(final TextStyle textStyle,
                                 final Border border,
                                 final TextStyle expected) {
        this.setBorderAndCheck(
            textStyle,
            Optional.of(border),
            expected
        );
    }

    final void setBorderAndCheck(final TextStyle textStyle,
                                 final Optional<Border> border,
                                 final TextStyle expected) {
        final TextStyle set = textStyle.setBorder(border);

        this.checkEquals(
            expected,
            set,
            () -> textStyle + " setBorder " + border
        );

        if (expected.equals(textStyle)) {
            assertSame(
                expected,
                set
            );
        }
    }

    // border...........................................................................................................

    @Test
    public final void testBorderWithNullBoxEdgeFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createStyleable()
                .border(null)
        );
    }

    final void borderAndCheck(final String textStyle,
                              final BoxEdge boxEdge) {
        this.borderAndCheck(
            TextStyle.parse(textStyle),
            boxEdge
        );
    }

    final void borderAndCheck(final TextStyle textStyle,
                              final BoxEdge boxEdge) {
        this.borderAndCheck(
            textStyle,
            boxEdge,
            Border.with(
                boxEdge,
                textStyle
            )
        );
    }

    final void borderAndCheck(final String textStyle,
                              final BoxEdge boxEdge,
                              final String expected) {
        this.borderAndCheck(
            TextStyle.parse(textStyle),
            boxEdge,
            Border.with(
                boxEdge,
                TextStyle.parse(expected)
            )
        );
    }

    final void borderAndCheck(final TextStyle textStyle,
                              final BoxEdge boxEdge,
                              final Border expected) {
        this.checkEquals(
            expected,
            textStyle.border(boxEdge),
            () -> textStyle + " border " + boxEdge
        );
    }

    // margin...........................................................................................................

    @Test
    public final void testMarginWithNullBoxEdgeFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createStyleable()
                .margin(null)
        );
    }

    // padding..........................................................................................................

    @Test
    public final void testPaddingWithNullBoxEdgeFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createStyleable()
                .margin(null)
        );
    }

    // textStylePatch...................................................................................................

    @Test
    public final void testTextStylePatchWithNullContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .textStylePatch(null)
        );
    }

    final void textStylePatchAndCheck(final TextStyle textStyle,
                                      final JsonNode expected) {
        this.textStylePatchAndCheck(
            textStyle,
            JSON_NODE_MARSHALL_CONTEXT,
            expected
        );
    }

    final void textStylePatchAndCheck(final TextStyle textStyle,
                                      final JsonNodeMarshallContext context,
                                      final JsonNode expected) {
        this.checkEquals(
            expected,
            textStyle.textStylePatch(context),
            textStyle::text
        );
    }

    // helpers .........................................................................................................

    final <TT extends TextNode> TT makeStyleNameParent(final TT child) {
        return this.styleName("parent-style-123")
            .setChildren(Lists.of(child))
            .children()
            .get(0)
            .cast();
    }

    final TextPlaceholderNode placeholder(final String placeholderName) {
        return TextNode.placeholder(TextPlaceholderName.with(placeholderName));
    }

    final TextStyleNameNode styleName(final String styleName) {
        return TextNode.styleName(TextStyleName.with(styleName));
    }

    // Styleable........................................................................................................

    @Override
    public final TextStyle createStyleable() {
        return this.createObject();
    }

    // ClassTesting.....................................................................................................

    @Override
    public final Class<TextStyle> type() {
        return Cast.to(this.textStyleType());
    }

    abstract Class<T> textStyleType();

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<TextStyle, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final TextStyle textStyle,
                final JsonNodeMarshallContext context) -> context.marshall(textStyle);
    }

    @Override
    public final TextStyle unmarshall(final JsonNode from,
                                      final JsonNodeUnmarshallContext context) {
        return TextStyle.unmarshall(
            from,
            context
        );
    }

    @Override
    public final TextStyle createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<TextStyle> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public final JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }
}
