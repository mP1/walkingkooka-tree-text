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
import walkingkooka.Cast;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

public final class LengthTest implements PublicClassTesting<Length<?>>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<Length<?>, JsonNodeMarshallContext>, Length<?>, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<Length<?>>,
    JsonNodeMarshallerUnmarshallerTesting<Length<?>, JsonNodeMarshallUnmarshallContext>,
    ParseStringTesting<Length<?>> {

    @Test
    public void testParseIncorrectUnitFails() {
        this.parseStringFails("12EM", IllegalArgumentException.class);
    }

    @Test
    public void testParseNone() {
        this.parseStringAndCheck("none", Length.none());
    }

    @Test
    public void testParseNoneUpperCase() {
        this.parseStringAndCheck("NONE", Length.none());
    }

    @Test
    public void testParseNormal() {
        this.parseStringAndCheck("normal", Length.normal());
    }

    @Test
    public void testParseNormalUpperCase() {
        this.parseStringAndCheck("NORMAL", Length.normal());
    }

    @Test
    public void testParseNumber() {
        this.parseStringAndCheck("123", Length.number(123.0));
    }

    @Test
    public void testParsePixels() {
        this.parseStringAndCheck("12.5px", Length.pixel(12.5));
    }

    @Test
    public void testParsePixelsUnitsUpperCase() {
        this.parseStringAndCheck("12.5PX", Length.pixel(12.5));
    }

    @Override
    public Length<?> parseString(final String text) {
        return Length.parse(text);
    }

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<Length<?>, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final Length<?> length,
                final JsonNodeMarshallContext context) -> context.marshall(length);
    }

    @Override
    public Length<?> unmarshall(final JsonNode from,
                                final JsonNodeUnmarshallContext context) {
        return Length.unmarshall(from, context);
    }

    @Override
    public Length<?> createJsonNodeMarshallingValue() {
        return Length.pixel(123.0);
    }

    @Override
    public Class<Length<?>> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // Class............................................................................................................

    @Override
    public Class<Length<?>> type() {
        return Cast.to(Length.class);
    }
}
