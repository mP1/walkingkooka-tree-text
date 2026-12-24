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

import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * A {@link List} that holds nullable {@link TextStyle textStyle}. Note that {@link #setElements(Collection)} translates
 * {@link TextStyle#EMPTY} into nulls.
 */
public final class TextStyleList extends AbstractList<TextStyle>
    implements ImmutableListDefaults<TextStyleList, TextStyle>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    JsonNodeMarshallable<JsonNodeMarshallContext> {

    public static TextStyleList fromStringLikeList(final StringLikeList stringLikeList) {
        Objects.requireNonNull(stringLikeList, "stringLikeList");

        return EMPTY.setElements(
            stringLikeList.stream()
                .map(
                    (final String string) -> CharSequences.isNullOrEmpty(string) ?
                        null :
                        TextStyle.parse(string)
                ).collect(Collectors.toList())
        );
    }

    public final static TextStyleList EMPTY = new TextStyleList(Lists.empty());

    // @VisibleForTesting
    TextStyleList(final List<TextStyle> list) {
        super();
        this.list = list;
    }

    @Override
    public TextStyle get(final int index) {
        return this.list.get(index);
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public void elementCheck(final TextStyle node) {
        // nulls allowed
    }

    @Override
    public TextStyleList setElements(final Collection<TextStyle> elements) {
        final TextStyleList textStyleList;

        if (elements instanceof TextStyleList) {
            textStyleList = (TextStyleList) elements;
        } else {
            Objects.requireNonNull(elements, "elements");
            List<TextStyle> copy = Lists.array();

            // translate TextStyle#EMPTY into null
            for (final TextStyle each : elements) {
                this.elementCheck(each);
                copy.add(
                    TextStyle.EMPTY.equals(each) ?
                        null :
                        each
                );
            }

            textStyleList =
                this.equals(copy) ?
                    this :
                    this.replaceTextStyles(copy);
        }

        return textStyleList;
    }

    @Override
    public TextStyleList subList(final int from,
                                 final int to) {
        return (TextStyleList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceTextStyles(
                    this.list.subList(
                        from,
                        to
                    )
                )
            );
    }

    private TextStyleList replaceTextStyles(final List<TextStyle> textStyles) {
        return textStyles.isEmpty() ?
            EMPTY :
            new TextStyleList(textStyles);
    }

    private final List<TextStyle> list;


    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        // null becomes empty String.
        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        (final TextStyle textStyle) -> null != textStyle ?
                            textStyle.text() :
                            ""
                    ).collect(Collectors.toList())
            );
    }

    // json.............................................................................................................

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(TextStyleList.class),
            TextStyleList::unmarshall,
            TextStyleList::marshall,
            TextStyleList.class
        );
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return context.marshall(this.csvStringList());
    }

    static TextStyleList unmarshall(final JsonNode node,
                                    final JsonNodeUnmarshallContext context) {
        return TextStyleList.fromStringLikeList(
            context.unmarshall(
                node,
                CsvStringList.class
            )
        );
    }
}
