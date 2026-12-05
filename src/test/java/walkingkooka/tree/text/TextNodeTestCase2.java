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
import walkingkooka.collect.map.Maps;
import walkingkooka.color.Color;
import walkingkooka.net.Url;
import walkingkooka.text.HasTextLengthTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.HasTextOffsetTesting;
import walkingkooka.tree.NodeTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class TextNodeTestCase2<N extends TextNode> extends TextNodeTestCase<TextNode>
    implements NodeTesting<TextNode, TextNodeName, TextStylePropertyName<?>, Object>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<N, JsonNodeMarshallContext>, N, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<N>,
    JsonNodeMarshallerUnmarshallerTesting<N, JsonNodeMarshallUnmarshallContext>,
    HasTextLengthTesting,
    HasTextOffsetTesting,
    StyleableTesting2<N>,
    HasTextTesting,
    TreePrintableTesting {

    TextNodeTestCase2() {
        super();
    }

    // normalize........................................................................................................

    final void normalizeAndCheck(final N node) {
        assertSame(
            node,
            node.normalize(),
            node::toString
        );
    }

    final void normalizeAndCheck(final N node,
                                 final TextNode expected) {
        if (node.equals(expected)) {
            this.normalizeAndCheck(node);
        } else {
            this.checkEquals(
                expected,
                node.normalize(),
                node::toString
            );
        }
    }

    // setText..........................................................................................................

    @Test
    public final void testSetTextWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createTextNode()
                .setText(null)
        );
    }

    final void setTextAndCheck(final N textNode,
                               final String text) {
        assertSame(
            textNode,
            textNode.setText(text)
        );
    }

    final void setTextAndCheck(final N textNode,
                               final String text,
                               final TextNode expected) {
        this.checkEquals(
            expected,
            textNode.setText(text)
        );
    }

    // SetAttributes....................................................................................................

    @Test
    public final void testSetAttributesEmpty() {
        final N textNode = this.createTextNode();
        assertSame(textNode, textNode.setAttributes(TextNode.NO_ATTRIBUTES));
    }

    final void setAttributeNotEmptyAndCheck() {
        final N before = this.createTextNode();
        final Map<TextStylePropertyName<?>, Object> attributes = Maps.of(TextStylePropertyName.FONT_STYLE, FontStyle.ITALIC);
        final TextNode after = before.setAttributes(attributes);
        assertNotSame(after, before);

        this.parentMissingCheck(after);
        this.childCountCheck(after, before);
        this.checkEquals(
            attributes,
            after.attributes(),
            "attributes"
        );
    }

    // textStyle........................................................................................................

    @Test
    public final void testTextStyle() {
        final N textNode = this.createTextNode();
        this.checkEquals(
            textNode.attributes(),
            textNode.textStyle()
                .textStylePropertiesMap()
        );

        this.textStyleAndCheck(
            textNode,
            TextStyle.EMPTY.setValues(
                textNode.attributes()
            )
        );
    }

    // setTextStyle.....................................................................................................

    @Test
    public final void testSetTextStyleWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> TextNode.EMPTY_TEXT.setTextStyle(null)
        );
    }

    @Test
    public final void testSetTextStyleWithEmpty() {
        final TextNode node = TextNode.image(Url.parseAbsolute("https://example.com/image.gif"));

        assertSame(
            node,
            node.setTextStyle(TextStyle.EMPTY)
        );
    }

    // HasTextOffset .....................................................................................................

    @Test
    public final void testTextOffset() {
        this.textOffsetAndCheck(this.createTextNode(), 0);
    }

    // toHtml...........................................................................................................

    final void toHtmlAndCheck(final TextNode node,
                              final String html) {

        this.toHtmlAndCheck(
            node,
            new FakeTextNodeContext() {
                @Override
                public Optional<Color> lookupColor(final Color color) {
                    return Optional.ofNullable(
                        color.isIndexed() || color.isNamed() ?
                            null :
                            color
                    );
                }
            },
            html
        );
    }

    final void toHtmlAndCheck(final TextNode node,
                              final TextNodeContext context,
                              final String html) {
        this.checkEquals(
            html,
            node.toHtml(
                context
            ),
            () -> node + " toHtml"
        );
    }

    // TextNodeVisitor..................................................................................................

    @Test
    public final void testVisitor() {
        new TextNodeVisitor() {
        }.accept(this.createNode());
    }

    // helpers .........................................................................................................

    @Override
    public final TextNode createNode() {
        return this.createTextNode();
    }

    abstract N createTextNode();

    @Override
    public final N createStyleable() {
        return this.createTextNode();
    }

    // class............................................................................................................

    @Override
    public final Class<TextNode> type() {
        return Cast.to(this.textNodeType());
    }

    abstract Class<N> textNodeType();

    @Override
    public final String typeNamePrefix() {
        return "Text";
    }

    // JsonNodeMarshallerUnmarshallerTesting.......................................................................................

    @Override
    public JsonNodeMarshaller<N, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final N textNode,
                final JsonNodeMarshallContext context) -> context.marshall(textNode);
    }

    @Override
    public final N createJsonNodeMarshallingValue() {
        return this.createTextNode();
    }

    @Override
    public Class<N> jsonNodeMarshallingValueType() {
        return Cast.to(
            this.type()
        );
    }

    @Override
    public final JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }
}
