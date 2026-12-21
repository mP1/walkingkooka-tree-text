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

import walkingkooka.Cast;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.currency.CurrencyLocaleContexts;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContexts;

import java.math.MathContext;
import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * An immutable list of {@link TextNode}. This exists primarily to support marshalling/unmarshalling JSON which does
 * not support generic types.
 * <pre>
 * [
 *   {
 *     "type": "text",
 *     "value": "Hello"
 *   },
 *   {
 *     "type": "hyperlink",
 *     "value": {
 *       "url": "https://example.com/link123"
 *     }
 *   }
 * ]
 * </pre>
 */
public final class TextNodeList extends AbstractList<TextNode>
    implements ImmutableListDefaults<TextNodeList, TextNode>,
    JsonNodeMarshallable<JsonNodeMarshallContext>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList {

    public static TextNodeList fromStringLikeList(final StringLikeList stringLikeList) {
        Objects.requireNonNull(stringLikeList, "stringLikeList");

        return EMPTY.setElements(
            stringLikeList.stream()
                .map(TextNodeList::fromString)
                .collect(Collectors.toList())
        );
    }

    /**
     * Handles converting individual {@link String} including null / empty into nullable {@link TextNode} instance.
     * <br>
     * This exists primarily to support SpreadsheetCell#fromDelimiterStringList
     */
    public static TextNode fromString(final String string) {
        return CharSequences.isNullOrEmpty(string) ?
            null :
            (TextNode)
                JSON_NODE_UNMARSHALL_CONTEXT.unmarshallWithType(
                    JsonNode.parse(string)
                );
    }

    private final static JsonNodeUnmarshallContext JSON_NODE_UNMARSHALL_CONTEXT = JsonNodeUnmarshallContexts.basic(
        ExpressionNumberKind.BIG_DECIMAL,
        (final String name) -> {
            throw new UnsupportedOperationException();
        }, // CanParseEnvironmentValueName
        CurrencyLocaleContexts.fake(), // CurrencyCodeLanguageTagContext
        MathContext.DECIMAL32
    );

    public static TextNodeList EMPTY = new TextNodeList(Lists.empty());

    // @VisibleForTesting
    TextNodeList(final List<TextNode> nodes) {
        this.nodes = nodes;
    }

    @Override
    public TextNode get(int index) {
        return this.nodes.get(index);
    }

    @Override
    public int size() {
        return this.nodes.size();
    }

    private final List<TextNode> nodes;

    @Override
    public void elementCheck(final TextNode node) {
        // null allowed
    }

    @Override
    public TextNodeList setElements(final Collection<TextNode> elements) {
        return (TextNodeList)
            this.setElementsMaybeCreate(
                elements,
                (final Collection<TextNode> collection) -> collection instanceof TextNodeList,
                this::elementCheck,
                this::replaceTextNodes
            );
    }

    @Override
    public TextNodeList subList(final int from,
                                final int to) {
        return (TextNodeList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceTextNodes(
                    this.nodes.subList(
                        from,
                        to
                    )
                )
            );
    }

    private TextNodeList replaceTextNodes(final List<TextNode> textNodes) {
        return textNodes.isEmpty() ?
            EMPTY :
            new TextNodeList(textNodes);
    }

    // json.............................................................................................................

    static TextNodeList unmarshall(final JsonNode node,
                                   final JsonNodeUnmarshallContext context) {
        return EMPTY.setElements(
            Cast.to(
                context.unmarshallListWithType(node)
            )
        );
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return context.marshallCollectionWithType(this);
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(TextNodeList.class),
            TextNodeList::unmarshall,
            TextNodeList::marshall,
            TextNodeList.class
        );
    }

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        TextNodeList::toDelimiterString
                    ).collect(Collectors.toList())
            );
    }

    /**
     * Handles converting individual nullable {@link TextNode} into a {@link String} which will appear within a
     * {@link DelimiterStringList}.
     * <br>
     * This exists mostly to assist SpreadsheetCell support for {@link HasCsvStringListPipeStringListSemiColonStringListTsvStringList}.
     */
    public static String toDelimiterString(final TextNode textNode) {
        return null == textNode ?
            "" :
            JSON_NODE_MARSHALL_CONTEXT.marshallWithType(textNode)
                .toString();
    }

    private final static JsonNodeMarshallContext JSON_NODE_MARSHALL_CONTEXT = JsonNodeMarshallContexts.basic();
}
