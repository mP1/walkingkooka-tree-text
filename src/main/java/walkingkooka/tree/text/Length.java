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

import walkingkooka.CanBeEmpty;
import walkingkooka.Cast;
import walkingkooka.HasValue;
import walkingkooka.datetime.DateTimeContexts;
import walkingkooka.math.DecimalNumberContexts;
import walkingkooka.text.CharSequences;
import walkingkooka.text.HasText;
import walkingkooka.text.cursor.parser.InvalidCharacterExceptionFactory;
import walkingkooka.text.cursor.parser.ParserContext;
import walkingkooka.text.cursor.parser.ParserContexts;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.math.MathContext;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Base class for any measure.
 */
public abstract class Length<V> implements HasText,
    CanBeEmpty,
    HasValue<Double>,
    HasTextStyleCaseSensitivity,
    JsonNodeMarshallable<JsonNodeMarshallContext> {

    /**
     * Parses text that contains a support measurement mostly a number and unit.
     */
    public static Length<?> parse(final String text) {
        checkText(text);

        return CASE_SENSITIVITY.equals(NoneLength.TEXT, text) ?
            NoneLength.INSTANCE :
            CASE_SENSITIVITY.equals(NormalLength.TEXT, text) ?
                NormalLength.INSTANCE :
                LengthUnit.tryAllParse(text);
    }

    private static String checkText(final String text) {
        return CharSequences.failIfNullOrEmpty(text, "text");
    }

    /**
     * Parses text that contains a normal literal.
     */
    public static NoneLength parseNone(final String text) {
        checkText(text);

        return NoneLength.parseNone0(text);
    }

    /**
     * Parses text that contains a normal literal.
     */
    public static NormalLength parseNormal(final String text) {
        checkText(text);

        return NormalLength.parseNormal0(text);
    }

    /**
     * Parses text that contains a number measurement.
     */
    public static NumberLength parseNumber(final String text) {
        checkText(text);

        return NumberLength.parseNumber0(text);
    }

    /**
     * Parses text that contains a pixel measurement, note the unit is required.
     */
    public static PixelLength parsePixels(final String text) {
        checkText(text);

        return PixelLength.parsePixels0(text);
    }

    final static ParserContext PARSER_CONTEXT = ParserContexts.basic(
        false, // canNumbersHaveGroupSeparator
        InvalidCharacterExceptionFactory.POSITION,
        ',',
        DateTimeContexts.fake(),
        DecimalNumberContexts.american(MathContext.DECIMAL32)
    );

    /**
     * {@see NoneLength}
     */
    public static NoneLength none() {
        return NoneLength.INSTANCE;
    }

    /**
     * {@see NormalLength}
     */
    public static NormalLength normal() {
        return NormalLength.INSTANCE;
    }

    /**
     * {@see NumberLength}
     */
    public static NumberLength number(final Double value) {
        return NumberLength.with(value);
    }

    /**
     * {@see PixelLength}
     */
    public static PixelLength pixel(final Double value) {
        return PixelLength.with(value);
    }

    /**
     * Package private to limit subclassing
     */
    Length() {
    }

    // clamp............................................................................................................

    /**
     * Useful to clamp a value between the given boundaries ignoring units. {@link NormalLength} cannot be clamped and
     * will always return the original value ignore the min/max.
     */
    public final Length<?> clamp(final Length<?> min,
                                 final Length<?> max) {
        Objects.requireNonNull(min, "min");
        if(min.isNormal()) {
            throw new IllegalArgumentException("Invalid min, must not be normal");
        }
        Objects.requireNonNull(max, "max");
        if(max.isNormal()) {
            throw new IllegalArgumentException("Invalid max, must not be normal");
        }

        final double minDoubleValue = min.value();
        final double maxDoubleValue = max.value();

        if (minDoubleValue > maxDoubleValue) {
            throw new IllegalArgumentException("Invalid min " + min + " > max " + max);
        }

        final Length<?> clamped;

        if (this.isNormal()) {
            clamped = this;
        } else {
            final double doubleValue = this.value();
            if (doubleValue < minDoubleValue) {
                clamped = this.setLength(min);
            } else {
                if (doubleValue > maxDoubleValue) {
                    clamped = this.setLength(max);
                } else {
                    clamped = this;
                }
            }
        }

        return clamped;
    }

    /**
     * Some lengths have a unit others do not. This helps {@link NumberLength} update the number component, keeping the original unit
     * as necessary.
     */
    abstract Length<?> setLength(final Length<?> length);

    /**
     * The unit portion of this length.
     */
    abstract public Optional<LengthUnit<V, Length<V>>> unit();

    // is ..............................................................................................................

    /**
     * Only {@link NoneLength} returns true.
     */
    public final boolean isNone() {
        return this instanceof NoneLength;
    }

    /**
     * Only {@link NormalLength} returns true.
     */
    public final boolean isNormal() {
        return this instanceof NormalLength;
    }

    /**
     * Only {@link NumberLength} returns true.
     */
    public final boolean isNumber() {
        return this instanceof NumberLength;
    }

    /**
     * Only {@link PixelLength} returns true.
     */
    public final boolean isPixel() {
        return this instanceof PixelLength;
    }

    // LengthVisitor....................................................................................................

    abstract void accept(final LengthVisitor visitor);

    // Object ..........................................................................................................

    @Override
    public abstract int hashCode();

    @Override
    public boolean equals(final Object other) {
        return this == other ||
            null != other && this.getClass() == other.getClass() &&
                this.equals0(Cast.to(other));
    }

    abstract boolean equals0(final Length<?> other);

    // JsonNodeContext..................................................................................................

    /**
     * Accepts a json string holding a number and unit.
     */
    static Length<?> unmarshall(final JsonNode node,
                                final JsonNodeUnmarshallContext context) {
        return unmarshall0(
            node,
            Length::parse,
            context
        );
    }

    /**
     * Accepts a json string holding a {@link NoneLength}
     */
    static NoneLength unmarshallNone(final JsonNode jsonNode,
                                     final JsonNodeUnmarshallContext context) {
        return unmarshall0(
            jsonNode,
            Length::parseNone,
            context
        );
    }

    /**
     * Accepts a json string holding a {@link NormalLength}
     */
    static NormalLength unmarshallNormal(final JsonNode jsonNode,
                                         final JsonNodeUnmarshallContext context) {
        return unmarshall0(
            jsonNode,
            Length::parseNormal,
            context
        );
    }

    /**
     * Accepts a json string holding a {@link NumberLength}
     */
    static NumberLength unmarshallNumber(final JsonNode node,
                                         final JsonNodeUnmarshallContext context) {
        return unmarshall0(
            node,
            Length::parseNumber,
            context
        );
    }

    /**
     * Accepts a json string holding a {@link PixelLength}.
     */
    static PixelLength unmarshallPixel(final JsonNode jsonNode,
                                       final JsonNodeUnmarshallContext context) {
        return unmarshall0(
            jsonNode,
            Length::parsePixels,
            context
        );
    }

    private static <L extends Length<?>> L unmarshall0(final JsonNode jsonNode,
                                                       final Function<String, L> factory,
                                                       final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        return factory.apply(
            jsonNode.stringOrFail()
        );
    }

    @Override
    public final JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return JsonNode.string(this.toString());
    }

    static {
        JsonNodeContext.register(
            "length",
            Length::unmarshall,
            Length::marshall,
            Length.class, NoneLength.class, NormalLength.class, NumberLength.class, PixelLength.class
        );
    }

    // HasText..........................................................................................................

    @Override
    public final String text() {
        return this.toString();
    }

    // CanBeEmpty.......................................................................................................

    @Override
    public final boolean isEmpty() {
        return false == this.isNormal() &&
            0 == Math.signum(
            this.value()
        );
    }
}
