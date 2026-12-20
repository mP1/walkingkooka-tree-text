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
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.ListTesting2;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.collect.list.SemiColonStringList;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.collect.list.StringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.net.HasAbsoluteUrlTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallableTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class TextNodeListTest implements ListTesting2<TextNodeList, TextNode>,
    PublicClassTesting<TextNodeList>,
    HasAbsoluteUrlTesting,
    ImmutableListTesting<TextNodeList, TextNode>,
    JsonNodeMarshallableTesting2<TextNodeList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<TextNodeList, JsonNodeUnmarshallContext>, TextNodeList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<TextNodeList, JsonNodeMarshallUnmarshallContext>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<TextNodeList> {

    private final static TextNode TEXT_NODE1 = TextNode.text("Hello");

    private final static TextNode TEXT_NODE2 = TextNode.hyperlink(ABSOLUTE_URL);

    private final static TextNode TEXT_NODE3 = TextNode.text("Hello333");

    private final static TextNode TEXT_NODE4 = TextNode.text("Hello444");

    private final static TextNode TEXT_NODE5 = TextNode.text("Hello555");

    @Test
    public void testGet() {
        this.getAndCheck(
            this.createList(),
            0, // index
            TEXT_NODE1 // expected
        );
    }

    @Test
    public void testGet2() {
        this.getAndCheck(
            this.createList(),
            1, // index
            TEXT_NODE2 // expected
        );
    }

    @Test
    public void testSetFails() {
        this.setFails(
            this.createList(),
            0, // index
            TEXT_NODE1 // expected
        );
    }

    @Test
    public void testRemoveIndexFails() {
        final TextNodeList list = this.createList();

        this.removeIndexFails(
            list,
            0
        );
    }

    @Test
    public void testRemoveElementFails() {
        final TextNodeList list = this.createList();

        this.removeFails(
            list,
            list.get(0)
        );
    }

    @Test
    public void testSetElementsWithEmptyList() {
        this.setElementsAndCheck(
            this.createList(),
            Lists.empty(),
            TextNodeList.EMPTY
        );
    }

    @Test
    public void testSetElementsWithListIncludesNull() {
        final List<TextNode> list = Lists.of(
            null,
            TEXT_NODE2
        );

        this.setElementsAndCheck(
            this.createList(),
            list,
            new TextNodeList(list)
        );
    }

    // subList..........................................................................................................

    private final static List<TextNode> ELEMENTS = Lists.of(
        TEXT_NODE1,
        TEXT_NODE2,
        TEXT_NODE3,
        TEXT_NODE4,
        TEXT_NODE5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            new TextNodeList(ELEMENTS),
            0,
            2,
            new TextNodeList(
                Lists.of(
                    TEXT_NODE1,
                    TEXT_NODE2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            new TextNodeList(ELEMENTS),
            2,
            4,
            new TextNodeList(
                Lists.of(
                    TEXT_NODE3,
                    TEXT_NODE4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            new TextNodeList(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new TextNodeList(
                Lists.of(
                    TEXT_NODE3,
                    TEXT_NODE4
                )
            )
        );
    }

    @Override
    public TextNodeList createList() {
        return new TextNodeList(
            Lists.of(
                TEXT_NODE1,
                TEXT_NODE2
            )
        );
    }

    // Json...........................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createList(),
            "[\n" +
                "  {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"type\": \"hyperlink\",\n" +
                "    \"value\": {\n" +
                "      \"url\": \"https://example.com\"\n" +
                "    }\n" +
                "  }\n" +
                "]"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "[\n" +
                "  {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"type\": \"hyperlink\",\n" +
                "    \"value\": {\n" +
                "      \"url\": \"https://example.com\"\n" +
                "    }\n" +
                "  }\n" +
                "]",
            this.createList()
        );
    }

    @Override
    public TextNodeList createJsonNodeMarshallable() {
        return this.createList();
    }

    @Override
    public JsonNodeUnmarshaller<TextNodeList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return TextNodeList::unmarshall;
    }

    @Override
    public TextNodeList createJsonNodeMarshallingValue() {
        return this.createList();
    }

    @Override
    public Class<TextNodeList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // firstOrEmpty.....................................................................................................

    @Test
    public void testFirstOrEmptyWhenEmpty() {
        this.firstOrEmptyAndCheck(
            TextNodeList.EMPTY
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        final Text first = TextNode.text("111");

        final TextNodeList list = new TextNodeList(
            Lists.of(
                first,
                Text.emptyText()
            )
        );

        this.firstOrEmptyAndCheck(
            list,
            first
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringListWithEmpty() {
        this.csvStringListAndCheck(
            TextStyleList.EMPTY,
            ""
        );
    }

    @Test
    public void testCsvStringListWithNotEmpty() {
        this.csvStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\"," +
                "," +
                "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""
        );
    }

    // HasPipeStringList................................................................................................

    @Test
    public void testPipeStringList() {
        this.pipeStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\"|" +
                "|" +
                "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""
        );
    }

    // HasSemiColonStringList...........................................................................................

    @Test
    public void testSemiColonStringList() {
        this.semiColonStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\";" +
                ";" +
                "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""
        );
    }

    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        this.tsvStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\"\t" +
                "\t" +
                "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""
        );
    }

    @Override
    public TextNodeList createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return TextNodeList.EMPTY.concat(
                TextNode.text("ABC")
            ).concat(null)
            .concat(
                TextNode.hyperlink(ABSOLUTE_URL)
            );
    }

    // toDelimiterString................................................................................................

    @Test
    public void testToDelimiterStringWithNull() {
        this.toDelimiterStringAndCheck(
            null,
            ""
        );
    }

    @Test
    public void testToDelimiterStringWithText() {
        this.toDelimiterStringAndCheck(
            TextNode.text("Hello"),
            "{\n" +
                "  \"type\": \"text\",\n" +
                "  \"value\": \"Hello\"\n" +
                "}"
        );
    }

    @Test
    public void testToDelimiterStringWithImageLink() {
        this.toDelimiterStringAndCheck(
            TextNode.image(ABSOLUTE_URL),
            "{\n" +
                "  \"type\": \"image\",\n" +
                "  \"value\": \"https://example.com\"\n" +
                "}"
        );
    }

    private void toDelimiterStringAndCheck(final TextNode textNode,
                                           final String expected) {
        this.checkEquals(
            TextNodeList.toDelimiterString(textNode),
            expected,
            () -> String.valueOf(textNode)
        );
    }

    // fromString.......................................................................................................

    @Test
    public void testFromStringWithNull() {
        this.fromStringAndCheck(
            null,
            null
        );
    }

    @Test
    public void testFromStringWithEmptyString() {
        this.fromStringAndCheck(
            "",
            null
        );
    }

    @Test
    public void testFromStringWithText() {
        this.fromStringAndCheck(
            "{\n  \"type\": \"text\",\n  \"value\": \"ABC\"\n}",
            TextNode.text("ABC")
        );
    }

    private void fromStringAndCheck(final String string,
                                    final TextNode expected) {
        this.checkEquals(
            expected,
            TextNodeList.fromString(string),
            () -> String.valueOf(string)
        );
    }

    // fromStringLikeList...............................................................................................

    @Test
    public void testFromStringLikeListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> TextNodeList.fromStringLikeList(null)
        );
    }

    @Test
    public void testFromStringLikeListWithEmpty() {
        this.fromStringLikeList(
            StringList.EMPTY,
            TextNodeList.EMPTY
        );
    }

    @Test
    public void testFromStringLikeListWithCsvStringListNotEmpty() {
        this.fromStringLikeList(
            CsvStringList.parse(
                "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\"," +
                    "," +
                    "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromStringLikeListWithPipeStringList() {
        this.fromStringLikeList(
            PipeStringList.parse(
                "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\"|" +
                    "|" +
                    "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""

            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromStringLikeListWithSemiStringList() {
        this.fromStringLikeList(
            SemiColonStringList.parse(
                "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\";" +
                    ";" +
                    "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""

            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromStringLikeListWithTsvStringList() {
        this.fromStringLikeList(
            TsvStringList.parse(
                "\"{\n  \"\"type\"\": \"\"text\"\",\n  \"\"value\"\": \"\"ABC\"\"\n}\"\t" +
                    "\t" +
                    "\"{\n  \"\"type\"\": \"\"hyperlink\"\",\n  \"\"value\"\": {\n    \"\"url\"\": \"\"https://example.com\"\"\n  }\n}\""

            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    private void fromStringLikeList(final StringLikeList strings,
                                    final TextNodeList expected) {
        this.checkEquals(
            expected,
            TextNodeList.fromStringLikeList(strings),
            strings::toString
        );
    }
    
    // class............................................................................................................

    @Override
    public Class<TextNodeList> type() {
        return TextNodeList.class;
    }
}
