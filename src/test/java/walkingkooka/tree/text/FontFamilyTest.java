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
import walkingkooka.InvalidCharacterException;
import walkingkooka.naming.NameTesting;
import walkingkooka.text.CaseSensitivity;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class FontFamilyTest implements NameTesting<FontFamily, FontFamily>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<FontFamily, JsonNodeMarshallContext>, FontFamily, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<FontFamily>,
    JsonNodeMarshallerUnmarshallerTesting<FontFamily, JsonNodeMarshallUnmarshallContext> {

    private final static String TEXT = "Times New Roman";

    // with.............................................................................................................

    @Test
    public void testWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> FontFamily.with(null)
        );
    }

    @Test
    public void testWithEmptyFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> FontFamily.with("")
        );
    }

    @Test
    public void testWithInvalidFirstFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> FontFamily.with("9")
        );
    }

    @Test
    public void testWithInvalidNonFirstFails() {
        assertThrows(
            InvalidCharacterException.class,
            () -> FontFamily.with("Hello\n")
        );
    }

    @Test
    public void testWithNameIncludesSpaces() {
        this.createNameAndCheck("Times New Roman");
    }

    @Override
    public FontFamily createName(final String name) {
        return FontFamily.with(name);
    }

    @Override
    public CaseSensitivity caseSensitivity() {
        return CaseSensitivity.INSENSITIVE;
    }

    @Override
    public String nameText() {
        return TEXT;
    }

    @Override
    public String differentNameText() {
        return "Different";
    }

    @Override
    public String nameTextLess() {
        return "Antiqua";
    }

    // json.............................................................................................................

    @Test
    public void testUnmarshallStringInvalidFails() {
        this.unmarshallFails(JsonNode.string(""));
    }

    @Test
    public void testUnmarshallString() {
        this.unmarshallAndCheck(
            JsonNode.string(TEXT),
            FontFamily.with(TEXT)
        );
    }

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createComparable(),
            JsonNode.string(TEXT)
        );
    }

    @Test
    @Override
    public void testMarshallUnmarshallTwice() {
        this.marshallUnmarshallTwiceAndCheck(this.createObject());
    }

    @Override
    public JsonNodeMarshaller<FontFamily, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final FontFamily fontFamily,
                final JsonNodeMarshallContext context) -> context.marshall(fontFamily);
    }

    @Override
    public FontFamily createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public FontFamily unmarshall(final JsonNode jsonNode,
                                 final JsonNodeUnmarshallContext context) {
        return FontFamily.unmarshall(
            jsonNode,
            context
        );
    }

    @Override
    public Class<FontFamily> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public void testTypeNaming() {
    }

    @Override
    public Class<FontFamily> type() {
        return FontFamily.class;
    }
}
