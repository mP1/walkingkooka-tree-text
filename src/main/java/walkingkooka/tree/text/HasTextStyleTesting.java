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

import walkingkooka.color.Color;
import walkingkooka.text.printer.TreePrintableTesting;

import java.util.Optional;

public interface HasTextStyleTesting extends TreePrintableTesting {

    TextStyle TEXT_STYLE = TextStyle.EMPTY.set(
        TextStylePropertyName.COLOR,
        Color.BLACK
    );

    TextStyle DIFFERENT_TEXT_STYLE = TextStyle.EMPTY.set(
        TextStylePropertyName.COLOR,
        Color.WHITE
    );

    Optional<TextStyle> OPTIONAL_TEXT_STYLE = Optional.of(TEXT_STYLE);

    Optional<TextStyle> OPTIONAL_DIFFERENT_TEXT_STYLE = Optional.of(DIFFERENT_TEXT_STYLE);

    default void textStyleAndCheck(final HasTextStyle has,
                                   final TextStyle expected) {
        this.checkEquals(
            expected,
            has.textStyle(),
            has::toString
        );
    }
}
