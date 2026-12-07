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
import walkingkooka.collect.set.Sets;
import walkingkooka.reflect.ConstantsTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Set;

public final class TextOverflowTest implements PublicClassTesting<TextOverflow>,
    ConstantsTesting<TextOverflow>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<TextOverflow, JsonNodeMarshallContext>, TextOverflow, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<TextOverflow, JsonNodeUnmarshallContext>, TextOverflow, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<TextOverflow, JsonNodeMarshallUnmarshallContext>,
    ParseStringTesting<TextOverflow> {

    // parse............................................................................................................

    @Test
    public void testParseUnknownConstant() {
        this.parseStringFails(
            "abc",
            new IllegalArgumentException("Invalid textOverflow: expected \"CLIP\", \"ELLIPSIS\" or quoted text got \"abc\"")
        );
    }

    @Test
    public void testParseMissingClosingQuote() {
        this.parseStringFails(
            "\"abc",
            new IllegalArgumentException("Missing closing quote")
        );
    }

    @Test
    public void testParseTwoQuoteStringsFails() {
        final String text = "\"abc\" \"def\"";

        this.parseStringInvalidCharacterFails(
            text,
            text.indexOf("d") - 1
        );
    }

    @Test
    public void testParseClipLowerCase() {
        this.parseStringAndCheck(
            "clip",
            TextOverflow.CLIP
        );
    }

    @Test
    public void testParseClipUpperCase() {
        this.parseStringAndCheck(
            "CLIP",
            TextOverflow.CLIP
        );
    }

    @Test
    public void testParseEllipsisLowerCase() {
        this.parseStringAndCheck(
            "ellipsis",
            TextOverflow.ELLIPSIS
        );
    }

    @Test
    public void testParseEllipsisUpperCase() {
        this.parseStringAndCheck(
            "ELLIPSIS",
            TextOverflow.ELLIPSIS
        );
    }

    @Test
    public void testParseQuotedText() {
        this.parseStringAndCheck(
            "\"Hello\"",
            TextOverflow.string("Hello")
        );
    }

    @Test
    public void testParseQuotedTextIgnoresLeadingSpaces() {
        this.parseStringAndCheck(
            " \"Hello\"",
            TextOverflow.string("Hello")
        );
    }

    @Test
    public void testParseQuotedTextIgnoresTrailingSpaces() {
        this.parseStringAndCheck(
            "\"Hello\" ",
            TextOverflow.string("Hello")
        );
    }

    @Test
    public void testParseQuotedTextIgnoresSurroundingSpaces() {
        this.parseStringAndCheck(
            " \"Hello\" ",
            TextOverflow.string("Hello")
        );
    }

    @Test
    public void testParseQuotedTextIncludesSpace() {
        this.parseStringAndCheck(
            "\"Hello Goodbye\"",
            TextOverflow.string("Hello Goodbye")
        );
    }

    @Test
    public void testParseQuotedTextIncludesEscapedDoubleQuote() {
        this.parseStringAndCheck(
            "\"Hello\\\"Goodbye\"",
            TextOverflow.string("Hello\"Goodbye")
        );
    }

    @Test
    public void testParseQuotedTextIncludesEscaping() {
        this.parseStringAndCheck(
            "\"Hello\t\\\"Good\'bye\"",
            TextOverflow.string("Hello\t\"Good'bye")
        );
    }

    @Override
    public TextOverflow parseString(final String text) {
        return TextOverflow.parse(text);
    }

    // json.............................................................................................................

    @Override
    public JsonNodeMarshaller<TextOverflow, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final TextOverflow textOverflow,
                final JsonNodeMarshallContext context) -> context.marshall(textOverflow);
    }

    @Override
    public JsonNodeUnmarshaller<TextOverflow, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return TextOverflow::unmarshall;
    }

    @Override
    public TextOverflow createJsonNodeMarshallingValue() {
        return TextOverflow.string("hello-123");
    }

    @Override
    public Class<TextOverflow> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    @Test
    public void testMarshallUnmarshallClip() {
        this.marshallUnmarshallTwiceAndCheck(TextOverflow.CLIP);
    }

    @Test
    public void testMarshallUnmarshallEllipsis() {
        this.marshallUnmarshallTwiceAndCheck(TextOverflow.ELLIPSIS);
    }

    @Test
    public void testMarshallUnmarshallString() {
        this.marshallUnmarshallTwiceAndCheck(
            TextOverflow.string("abc123")
        );
    }

    @Test
    public void testMarshallUnmarshallString2() {
        this.marshallUnmarshallTwiceAndCheck(
            TextOverflow.string("CLIP")
        );
    }

    @Test
    public void testMarshallUnmarshallString3() {
        this.marshallUnmarshallTwiceAndCheck(
            TextOverflow.string("ELLIPSIS")
        );
    }

    // class............................................................................................................

    @Override
    public Class<TextOverflow> type() {
        return TextOverflow.class;
    }

    // ConstantTesting..................................................................................................

    @Override
    public Set<TextOverflow> intentionalDuplicateConstants() {
        return Sets.empty();
    }
}
