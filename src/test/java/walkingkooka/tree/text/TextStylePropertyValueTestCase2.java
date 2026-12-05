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

import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

public abstract class TextStylePropertyValueTestCase2<V> extends TextStylePropertyValueTestCase<V>
    implements JsonNodeMarshallerTesting2<JsonNodeMarshaller<V, JsonNodeMarshallContext>, V, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<V>,
    JsonNodeMarshallerUnmarshallerTesting<V, JsonNodeMarshallUnmarshallContext>,
    PublicClassTesting<V> {

    TextStylePropertyValueTestCase2() {
        super();
    }

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<V, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final V value,
                final JsonNodeMarshallContext context) -> context.marshall(value);
    }

    @Override
    public final V createJsonNodeMarshallingValue() {
        return this.createTextStylePropertyValue();
    }

    @Override
    public final Class<V> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public final JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }
}
