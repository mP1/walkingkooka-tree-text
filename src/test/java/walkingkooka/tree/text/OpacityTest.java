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
import walkingkooka.HasValueTesting;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.set.Sets;
import walkingkooka.compare.ComparableTesting2;
import walkingkooka.reflect.ConstantsTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class OpacityTest implements PublicClassTesting<Opacity>,
    ComparableTesting2<Opacity>,
    ConstantsTesting<Opacity>,
    HasTextTesting,
    ParseStringTesting<Opacity>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<Opacity, JsonNodeMarshallContext>, Opacity, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<Opacity, JsonNodeUnmarshallContext>, Opacity, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<Opacity, JsonNodeMarshallUnmarshallContext>,
    ToStringTesting,
    HasValueTesting,
    ThrowableTesting {

    private final static double VALUE = 0.25;

    @Test
    public void testWithNegativeValueFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> Opacity.with(-0.1)
        );

        this.getMessageAndCheck(
            thrown,
            "Invalid value -0.1 not between 0.0 and 1.0"
        );
    }

    @Test
    public void testWithGreaterValueFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> Opacity.with(1.01)
        );

        this.getMessageAndCheck(
            thrown,
            "Invalid value 1.01 not between 0.0 and 1.0"
        );
    }

    @Test
    public void testWith() {
        final double value = 0.5;
        final Opacity size = Opacity.with(value);
        this.valueAndCheck(
            size,
            value
        );
    }

    @Test
    public void testWithTransparentValue() {
        assertSame(
            Opacity.TRANSPARENT,
            Opacity.with(Opacity.TRANSPARENT.value())
        );
    }

    @Test
    public void testWithOpaqueValue() {
        assertSame(
            Opacity.OPAQUE,
            Opacity.with(Opacity.OPAQUE.value())
        );
    }

    // parseString......................................................................................................

    @Test
    public void testParseWithInvalidNumberFails() {
        this.parseStringInvalidCharacterFails(
            "A0.5",
            'A'
        );
    }

    @Test
    public void testParseWithInvalidNumberFails2() {
        this.parseStringInvalidCharacterFails(
            "0.5A",
            'A'
        );
    }

    @Test
    public void testParseNumberWithoutPercentageSign() {
        this.parseStringAndCheck(
            "0.5",
            Opacity.with(0.5)
        );
    }

    @Test
    public void testParseOpaque() {
        this.parseStringAndCheck(
            Opacity.OPAQUE_TEXT,
            Opacity.OPAQUE
        );
    }

    @Test
    public void testParseTransparent() {
        this.parseStringAndCheck(
            Opacity.TRANSPARENT_TEXT,
            Opacity.TRANSPARENT
        );
    }

    @Test
    public void testParseNumberPercent() {
        this.parseStringAndCheck(
            "50%",
            Opacity.with(0.5)
        );
    }

    @Test
    public void testParseNumberPercentWithDecimal() {
        this.parseStringAndCheck(
            "50.000%",
            Opacity.with(0.5)
        );
    }

    @Override
    public Opacity parseString(final String text) {
        return Opacity.parse(text);
    }

    // HasText..........................................................................................................

    @Test
    public void testTextWithOpaque() {
        this.textAndCheck(
            Opacity.OPAQUE,
            "opaque"
        );
    }

    @Test
    public void testTextWithTransparent() {
        this.textAndCheck(
            Opacity.TRANSPARENT,
            "transparent"
        );
    }

    @Test
    public void testTextWithValue() {
        this.textAndCheck(
            Opacity.with(0.5),
            "0.5"
        );
    }

    // json.............................................................................................................

    @Test
    public void testUnmarshallBooleanFails() {
        this.unmarshallFails(JsonNode.booleanNode(true));
    }

    @Test
    public void testUnmarshallInvalidStringFails() {
        this.unmarshallFails(JsonNode.string("not transparent or opaque"));
    }

    @Test
    public void testUnmarshallArrayFails() {
        this.unmarshallFails(JsonNode.array());
    }

    @Test
    public void testUnmarshallObjectFails() {
        this.unmarshallFails(JsonNode.object());
    }

    @Test
    public void testUnmarshallNumberInvalidFails() {
        this.unmarshallFails(JsonNode.number(-1));
    }

    @Test
    public void testUnmarshallTransparent() {
        this.unmarshallAndCheck(JsonNode.string("transparent"),
            Opacity.TRANSPARENT);
    }

    @Test
    public void testUnmarshallOpaque() {
        this.unmarshallAndCheck(JsonNode.string("opaque"),
            Opacity.OPAQUE);
    }

    @Test
    public void testUnmarshallOpaque2() {
        this.unmarshallAndCheck(JsonNode.array()
                .appendChild(JsonNode.string("opaque"))
                .get(0),
            Opacity.OPAQUE);
    }

    @Test
    public void testUnmarshallNumber() {
        final double value = 0.25;
        this.unmarshallAndCheck(JsonNode.number(value),
            Opacity.with(value));
    }

    @Test
    public void testMarshall() {
        this.marshallAndCheck(this.createComparable(), JsonNode.number(VALUE));
    }

    @Test
    @Override
    public void testMarshallUnmarshallTwice() {
        this.marshallUnmarshallTwiceAndCheck(this.createObject());
    }

    @Test
    public void testMarshallUnmarshallTransparent() {
        this.marshallUnmarshallTwiceAndCheck(Opacity.TRANSPARENT);
    }

    @Test
    public void testMarshallUnmarshallOpaque() {
        this.marshallUnmarshallTwiceAndCheck(Opacity.OPAQUE);
    }

    @Override
    public JsonNodeMarshaller<Opacity, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final Opacity opacity,
                final JsonNodeMarshallContext context) -> context.marshall(opacity);
    }

    @Override
    public JsonNodeUnmarshaller<Opacity, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return Opacity::unmarshall;
    }

    @Override
    public Opacity createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<Opacity> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // Comparable.......................................................................................................

    @Override
    public Opacity createComparable() {
        return Opacity.with(VALUE);
    }

    // toString.........................................................................................................

    @Test
    public void testToStringOpaque() {
        this.toStringAndCheck(
            Opacity.OPAQUE,
            "opaque"
        );
    }

    @Test
    public void testToStringTransparent() {
        this.toStringAndCheck(
            Opacity.TRANSPARENT,
            "transparent"
        );
    }

    @Test
    public void testToString() {
        this.toStringAndCheck(
            Opacity.with(0.25),
            "25%"
        );
    }

    // constants........................................................................................................

    @Override
    public Set<Opacity> intentionalDuplicateConstants() {
        return Sets.empty();
    }

    // class............................................................................................................

    @Override
    public Class<Opacity> type() {
        return Opacity.class;
    }
}
