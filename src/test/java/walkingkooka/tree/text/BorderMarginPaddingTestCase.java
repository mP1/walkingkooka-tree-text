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
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.map.Maps;
import walkingkooka.color.Color;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class BorderMarginPaddingTestCase<T extends BorderMarginPadding> implements PublicClassTesting<T>,
    HashCodeEqualsDefinedTesting2<T>,
    ToStringTesting,
    HasTextStyleTesting,
    HasTextTesting,
    ParseStringTesting<T>,
    TreePrintableTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<T, JsonNodeMarshallContext>, T, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<T, JsonNodeUnmarshallContext>, T, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<T, JsonNodeMarshallUnmarshallContext>,
    CanBeEmptyTesting {

    BorderMarginPaddingTestCase() {
        super();
    }

    @Test
    public final void testWithNullTextStyleFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding(
                BoxEdge.RIGHT,
                null
            )
        );
    }

    @Test
    public final void testWithEmptyTextStyle() {
        final TextStyle textStyle = TextStyle.EMPTY;

        for (BoxEdge edge : BoxEdge.values()) {
            final T borderMarginPadding = this.createBorderMarginPadding(edge, textStyle);
            this.check(borderMarginPadding, edge, textStyle);
            assertSame(
                borderMarginPadding,
                this.createBorderMarginPadding(
                    edge,
                    textStyle
                )
            );
        }
    }

    // edge........................................................................................................

    @Test
    public final void testEdge() {
        for (BoxEdge edge : BoxEdge.values()) {
            this.edgeAndCheck(
                this.createBorderMarginPadding(
                    edge,
                    TEXT_STYLE
                ),
                edge
            );
        }
    }

    final void edgeAndCheck(final BorderMarginPadding borderMarginPadding,
                            final BoxEdge expected) {
        this.checkEquals(
            expected,
            borderMarginPadding.edge(),
            () -> "edge " + borderMarginPadding
        );
    }

    @Test
    public final void testSetEdgeSame() {
        for (BoxEdge edge : BoxEdge.values()) {
            this.setEdgeAndCheck(
                this.createBorderMarginPadding(
                    edge,
                    TEXT_STYLE
                ),
                edge
            );
        }
    }

    @Test
    public final void testSetEdgeDifferent() {
        final BoxEdge different = BoxEdge.RIGHT;

        this.setEdgeAndCheck(
            this.createBorderMarginPadding(
                BoxEdge.LEFT,
                TEXT_STYLE
            ),
            different,
            this.createBorderMarginPadding(
                different,
                TextStyle.EMPTY
            )
        );
    }

    final void setEdgeAndCheck(final BorderMarginPadding borderMarginPadding,
                               final BoxEdge edge) {
        this.setEdgeAndCheck(
            borderMarginPadding,
            edge,
            borderMarginPadding
        );
    }

    final void setEdgeAndCheck(final BorderMarginPadding borderMarginPadding,
                               final BoxEdge edge,
                               final BorderMarginPadding expected) {
        if (borderMarginPadding.edge().equals(edge)) {
            assertSame(
                expected,
                borderMarginPadding.setEdge(edge),
                () -> borderMarginPadding + " setEdge " + edge
            );
        } else {
            this.checkEquals(
                expected,
                borderMarginPadding.setEdge(edge),
                () -> borderMarginPadding + " setEdge " + edge
            );
        }
    }

    // width............................................................................................................

    @Test
    public final void testWidth() {
        final Length<?> width = Length.pixel(2.5);
        final BoxEdge edge = BoxEdge.BOTTOM;
        final T borderMarginPadding = this.createBorderMarginPadding(edge, this.textStyle(this.widthPropertyName(edge), width));
        this.checkEquals(Optional.of(width), borderMarginPadding.width(), "width");
    }

    @Test
    public final void testSetWidthSame() {
        final Length<?> width = Length.pixel(2.5);
        final BoxEdge edge = BoxEdge.TOP;
        final T borderMarginPadding = this.createBorderMarginPadding(edge, this.textStyle(this.widthPropertyName(edge), width));
        assertSame(borderMarginPadding, borderMarginPadding.setWidth(Optional.of(width)));
    }

    @Test
    public final void testSetWidthDifferent() {
        final Length<?> width = Length.pixel(2.5);
        final BoxEdge edge = BoxEdge.LEFT;
        final TextStylePropertyName<Length<?>> propertyName = this.widthPropertyName(edge);
        final T borderMarginPadding = this.createBorderMarginPadding(edge, this.textStyle(propertyName, width));

        final Length<?> differentWidth = Length.pixel(99.0);
        final BorderMarginPadding different = borderMarginPadding.setWidth(Optional.of(differentWidth));

        assertNotSame(borderMarginPadding, different);
        this.textStyleAndCheck(
            different,
            this.textStyle(propertyName, differentWidth)
        );
    }

    @Test
    public final void testSetWidthDifferent2() {
        final TextStylePropertyName<Color> color = TextStylePropertyName.COLOR;

        final Map<TextStylePropertyName<?>, Object> properties = Maps.ordered();
        properties.put(
            color,
            Color.BLACK // removed
        );

        final BoxEdge edge = BoxEdge.RIGHT;

        final TextStylePropertyName<Length<?>> widthPropertyName = this.widthPropertyName(edge);

        properties.put(
            widthPropertyName,
            Length.pixel(1.0)
        );


        final T borderMarginPadding = this.createBorderMarginPadding(
            edge,
            TextStyle.EMPTY.setValues(properties)
        );

        final Length<?> differentWidth = Length.pixel(99.0);
        final BorderMarginPadding different = borderMarginPadding.setWidth(
            Optional.of(differentWidth)
        );

        assertNotSame(
            borderMarginPadding,
            different
        );

        properties.put(
            widthPropertyName,
            differentWidth
        );

        properties.remove(color);

        this.textStyleAndCheck(
            different,
            TextStyle.EMPTY.setValues(properties)
        );
    }

    @Test
    public final void testSetWidthRemoved() {
        final BoxEdge edge = BoxEdge.RIGHT;

        final Map<TextStylePropertyName<?>, Object> properties = Maps.ordered();
        properties.put(TextStylePropertyName.COLOR, Color.parseRgb("#444"));
        properties.put(this.widthPropertyName(edge), Length.pixel(1.5));

        final T borderMarginPadding = this.createBorderMarginPadding(
            edge,
            TextStyle.EMPTY.setValues(properties)
        );

        final BorderMarginPadding different = borderMarginPadding.setWidth(Optional.empty());

        assertNotSame(borderMarginPadding, different);

        this.textStyleAndCheck(
            different,
            TextStyle.EMPTY
        );
    }

    // getProperty......................................................................................................

    final <V> void getPropertyAndCheck(final T borderMappingPadding,
                                       final TextStylePropertyName<V> propertyName) {
        this.getPropertyAndCheck(
            borderMappingPadding,
            propertyName,
            Optional.empty()
        );
    }

    final <V> void getPropertyAndCheck(final T borderMappingPadding,
                                       final TextStylePropertyName<V> propertyName,
                                       final V expected) {
        this.getPropertyAndCheck(
            borderMappingPadding,
            propertyName,
            Optional.of(expected)
        );
    }

    final <V> void getPropertyAndCheck(final T borderMappingPadding,
                                       final TextStylePropertyName<V> propertyName,
                                       final Optional<V> expected) {
        this.checkEquals(
            expected,
            borderMappingPadding.getProperty(propertyName),
            () -> borderMappingPadding + " getProperty " + propertyName
        );
    }

    // setProperty......................................................................................................

    @Test
    public final void testSetPropertyWithNullNameFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding()
                .setProperty(
                    null,
                    "Hello"
                )
        );
    }

    @Test
    public final void testSetPropertyWithNullValueFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding()
                .setOrRemoveProperty(
                    this.widthPropertyName(BoxEdge.TOP),
                    null
                )
        );
    }

    final <V> void setPropertyAndCheck(final T borderMappingPadding,
                                       final TextStylePropertyName<V> name,
                                       final V value) {
        this.setPropertyAndCheck(
            borderMappingPadding,
            name,
            value,
            borderMappingPadding
        );
    }

    final <V> void setPropertyAndCheck(final T borderMappingPadding,
                                       final TextStylePropertyName<V> name,
                                       final V value,
                                       final T expected) {
        if (expected.equals(borderMappingPadding)) {
            assertSame(
                expected,
                borderMappingPadding.setProperty(
                    name,
                    value
                ),
                () -> borderMappingPadding + " setProperty " + name + " " + value
            );
        } else {
            this.checkEquals(
                expected,
                borderMappingPadding.setProperty(
                    name,
                    value
                ),
                () -> borderMappingPadding + " setProperty " + name + " " + value
            );
        }
    }

    // removeProperty...................................................................................................

    @Test
    public final void testRemovePropertyWithNullNameFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding()
                .removeProperty(
                    null
                )
        );
    }

    final <V> void removePropertyAndCheck(final T borderMappingPadding,
                                          final TextStylePropertyName<V> name) {
        this.removePropertyAndCheck(
            borderMappingPadding,
            name,
            borderMappingPadding
        );
    }

    final <V> void removePropertyAndCheck(final T borderMappingPadding,
                                          final TextStylePropertyName<V> name,
                                          final T expected) {
        if (expected.equals(borderMappingPadding)) {
            assertSame(
                expected,
                borderMappingPadding.removeProperty(name),
                () -> borderMappingPadding + " removeProperty " + name
            );
        } else {
            this.checkEquals(
                expected,
                borderMappingPadding.removeProperty(
                    name
                ),
                () -> borderMappingPadding + " removeProperty " + name
            );
        }
    }
    
    // setOrRemoveProperty..............................................................................................

    @Test
    public final void testSetOrRemovePropertyWithNullNameFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding()
                .setOrRemoveProperty(
                    null,
                    Optional.empty()
                )
        );
    }

    @Test
    public final void testSetOrRemovePropertyWithNullInvalidNameFails() {
        assertThrows(
            InvalidTextStylePropertyNameException.class,
            () -> this.createBorderMarginPadding()
                .setOrRemoveProperty(
                    TextStylePropertyName.TEXT_ALIGN,
                    Optional.empty()
                )
        );
    }

    @Test
    public final void testSetOrRemovePropertyWithNullValueFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding()
                .setOrRemoveProperty(
                    this.widthPropertyName(BoxEdge.TOP),
                    null
                )
        );
    }

    final <V> void setOrRemovePropertyAndCheck(final T borderMappingPadding,
                                               final TextStylePropertyName<V> name,
                                               final T expected) {
        this.setOrRemovePropertyAndCheck(
            borderMappingPadding,
            name,
            Optional.empty(),
            expected
        );
    }

    final <V> void setOrRemovePropertyAndCheck(final T borderMappingPadding,
                                               final TextStylePropertyName<V> name,
                                               final V value) {
        this.setOrRemovePropertyAndCheck(
            borderMappingPadding,
            name,
            Optional.of(value)
        );
    }

    final <V> void setOrRemovePropertyAndCheck(final T borderMappingPadding,
                                               final TextStylePropertyName<V> name,
                                               final Optional<V> value) {
        this.setOrRemovePropertyAndCheck(
            borderMappingPadding,
            name,
            value,
            borderMappingPadding
        );
    }

    final <V> void setOrRemovePropertyAndCheck(final T borderMappingPadding,
                                               final TextStylePropertyName<V> name,
                                               final V value,
                                               final T expected) {
        this.setOrRemovePropertyAndCheck(
            borderMappingPadding,
            name,
            Optional.of(value),
            expected
        );
    }

    final <V> void setOrRemovePropertyAndCheck(final T borderMappingPadding,
                                               final TextStylePropertyName<V> name,
                                               final Optional<V> value,
                                               final T expected) {
        if (expected.equals(borderMappingPadding)) {
            assertSame(
                expected,
                borderMappingPadding.setOrRemoveProperty(
                    name,
                    value
                ),
                () -> borderMappingPadding + " setOrRemoveProperty " + name + " " + value.orElse(null)
            );
        } else {
            this.checkEquals(
                expected,
                borderMappingPadding.setOrRemoveProperty(
                    name,
                    value
                ),
                () -> borderMappingPadding + " setOrRemoveProperty " + name + " " + value.orElse(null)
            );
        }
    }

    // clamp............................................................................................................

    @Test
    public final void testClampWithNullMinFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding()
                .clamp(
                    null,
                    Length.none()
                )
        );
    }

    @Test
    public final void testClampWithNullMaxFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createBorderMarginPadding()
                .clamp(
                    null,
                    Length.none()
                )
        );
    }

    final void clampAndCheck(final String borderMappingPadding,
                             final Length<?> min,
                             final Length<?> max) {
        this.clampAndCheck(
            this.parseString(borderMappingPadding),
            min,
            max
        );
    }

    final void clampAndCheck(final T borderMappingPadding,
                             final Length<?> min,
                             final Length<?> max) {
        this.clampAndCheck(
            borderMappingPadding,
            min,
            max,
            borderMappingPadding
        );
    }

    final void clampAndCheck(final String borderMappingPadding,
                             final Length<?> min,
                             final Length<?> max,
                             final String expected) {
        this.clampAndCheck(
            this.parseString(borderMappingPadding),
            min,
            max,
            this.parseString(expected)
        );
    }

    final void clampAndCheck(final T borderMappingPadding,
                             final Length<?> min,
                             final Length<?> max,
                             final T expected) {
        this.checkEquals(
            expected,
            borderMappingPadding.clamp(
                min,
                max
            ),
            () -> borderMappingPadding + " clamp " + min + " " + max
        );
    }

    // equals...........................................................................................................

    @Test
    public final void testEqualsDifferentDirection() {
        this.checkNotEquals(
            this.createBorderMarginPadding(
                BoxEdge.LEFT,
                TEXT_STYLE
            ),
            this.createBorderMarginPadding(
                BoxEdge.RIGHT,
                TEXT_STYLE
            )
        );
    }

    // helpers..........................................................................................................

    final T createBorderMarginPadding() {
        return this.createBorderMarginPadding(
            BoxEdge.ALL,
            TextStyle.EMPTY
        );
    }

    abstract T createBorderMarginPadding(final BoxEdge edge,
                                         final TextStyle textStyle);

    abstract TextStylePropertyName<Length<?>> widthPropertyName(final BoxEdge edge);

    final <TT> TextStyle textStyle(final TextStylePropertyName<TT> propertyName,
                                   final TT value) {
        return TextStyle.EMPTY.setValues(
            Maps.of(
                propertyName,
                value
            )
        );
    }

    final void check(final BorderMarginPadding borderMarginPadding,
                     final BoxEdge edge,
                     final TextStyle textStyle) {
        this.edgeAndCheck(
            borderMarginPadding,
            edge
        );

        this.textStyleAndCheck(
            borderMarginPadding,
            textStyle
        );
    }

    // json.............................................................................................................

    @Override
    public final JsonNodeMarshaller<T, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final T borderMarginPadding,
                final JsonNodeMarshallContext context) -> context.marshall(borderMarginPadding);
    }

    @Override
    public final T createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<T> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public final JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HashCodeEqualsDefined............................................................................................

    @Override
    public final T createObject() {
        return this.createBorderMarginPadding(
            BoxEdge.LEFT,
            TEXT_STYLE
        );
    }
}
