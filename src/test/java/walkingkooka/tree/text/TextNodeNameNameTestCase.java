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
import walkingkooka.naming.Name;
import walkingkooka.naming.NameTesting2;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.text.CaseSensitivity;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeMarshallableTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class TextNodeNameNameTestCase<N extends Name & Comparable<N> & JsonNodeMarshallable<JsonNodeMarshallContext>> implements NameTesting2<N, N>,
    JsonNodeMarshallableTesting2<N, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<N, JsonNodeUnmarshallContext>, N, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<N, JsonNodeMarshallUnmarshallContext>,
    ThrowableTesting,
    TreePrintableTesting {

    TextNodeNameNameTestCase() {
        super();
    }

    @Test
    public final void testWithDashDashFails() {
        if(false == this instanceof TextStylePropertyNameTest) {
            final InvalidCharacterException thrown = assertThrows(
                InvalidCharacterException.class,
                () -> this.createName("abc-def--ghi")
            );

            this.getMessageAndCheck(
                thrown,
                "Invalid character '-' at 8"
            );
        }
    }

    @Override
    public final String nameText() {
        return "color";
    }

    @Override
    public final String differentNameText() {
        return "text-align";
    }

    @Override
    public final String nameTextLess() {
        return "background-color";
    }

    @Override
    public final int minLength() {
        return TextNodeNameName.MIN_LENGTH;
    }

    @Override
    public final int maxLength() {
        return TextNodeNameName.MAX_LENGTH;
    }

    @Override
    public final String possibleValidChars(final int position) {
        return 0 == position ?
            ASCII_LETTERS :
            (position & 1) == 0 ?
                ASCII_LETTERS_DIGITS + "-" :
                ASCII_LETTERS_DIGITS;
    }

    @Override
    public final String possibleInvalidChars(final int position) {
        return 0 == position ?
            CONTROL + ASCII_DIGITS :
            CONTROL;
    }

    // HasCaseSensitivity...............................................................................................

    @Override
    public final CaseSensitivity caseSensitivity() {
        return TextStyle.CASE_SENSITIVITY;
    }

    // Json.............................................................................................................

    @Override
    public N createJsonNodeMarshallable() {
        return this.createObject();
    }

    @Override
    public final N createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public final Class<N> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public final JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // TypeNameTesting...................................................................................................

    @Override
    public final String typeNamePrefix() {
        return "Text";
    }
}
