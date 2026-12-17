/*
 * Copyright (c) 2023, 2026, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package jfx.incubator.scene.control.richtext.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import com.sun.jfx.incubator.scene.control.richtext.RichParagraphHelper;
import com.sun.jfx.incubator.scene.control.richtext.TextCell;

/**
 * Represents a single immutable paragraph within the {@code StyledModel}.
 * A single paragraph may contain either:
 * <ul>
 * <li>A number of {@code StyledSegments} such as styled text or {@code Supplier}s of embedded {@code Node}s
 * <li>A supplier of a single {@code Region} which fills the entire paragraph
 * </ul>
 *
 * @since 24
 */
public abstract class RichParagraph {
    static { initAccessor(); }

    /**
     * The constructor.
     */
    public RichParagraph() {
    }

    /**
     * Creates a paragraph consisting of a single Rectangle.
     * The paragraph will typically assume its Rectangle preferred size, or,
     * when the text wrap mode is on, might get resized to fit the available width.
     * <p>
     * The supplied generator must not cache or keep reference to the created Node,
     * but the created Node can keep a reference to the model or a property therein.
     * <p>
     * For example, a bidirectional binding between an inline control and some property in the model
     * would synchronize the model with all the views that use it.
     *
     * @param paragraphGenerator the content generator, cannot be null
     * @return the RichParagraph instance
     */
    public static RichParagraph of(Supplier<Region> paragraphGenerator) {
        Objects.requireNonNull(paragraphGenerator);
        return new RichParagraph() {
            @Override
            public final Supplier<Region> getParagraphRegion() {
                return paragraphGenerator;
            }

            @Override
            public final String getPlainText() {
                return "";
            }

            @Override
            public void export(int start, int end, StyledOutput out) throws IOException {
                StyledSegment seg = StyledSegment.ofRegion(paragraphGenerator);
                out.consume(seg);
            }

            @Override
            public int getSegmentCount() {
                return 0;
            }

            @Override
            public StyledSegment getSegment(int index) {
                throw new IndexOutOfBoundsException();
            }

            @Override
            boolean isEmpty() {
                return false;
            }
        };
    }

    /**
     * Returns the generator for this paragraph {@code Region} representation.
     * This method returns a non-null value when the paragraph is represented by a single {@code Region}.
     *
     * @return the generator, or null
     */
    public Supplier<Region> getParagraphRegion() {
        return null;
    }

    /**
     * Returns the plain text of this paragraph, or null.
     * @return the plain text
     */
    public abstract String getPlainText();

    /**
     * Returns the number of segments in the paragraph.
     * @return the number of segments
     * @since 26
     */
    public abstract int getSegmentCount();

    /**
     * Returns the segment at the specified index.
     * @param index the segment index
     * @return the segment
     * @throws IndexOutOfBoundsException if the index is outside of the range {@code 0 ... getSegmentCount()-1} (inclusive)
     * @since 26
     */
    public abstract StyledSegment getSegment(int index);

    /**
     * Returns the paragraph attributes.
     * @return the paragraph attributes, can be null
     */
    public StyleAttributeMap getParagraphAttributes() {
        return null;
    }

    // see VFlow.createTextCell()
    List<Consumer<TextCell>> getHighlights() {
        return null;
    }

    // for use by StyledTextModel
    void export(int start, int end, StyledOutput out) throws IOException {
        int sz = getSegmentCount();
        if (sz == 0) {
            out.consume(StyledSegment.of(""));
        } else {
            int off = 0;
            for (int i = 0; i < sz; i++) {
                StyledSegment seg = getSegment(i);
                String text = seg.getText();
                int len = (text == null ? 0 : text.length());
                if (start <= (off + len)) {
                    int ix0 = Math.max(0, start - off);
                    int ix1 = Math.min(len, end - off);
                    if (ix1 > ix0) {
                        StyledSegment ss = seg.subSegment(ix0, ix1);
                        out.consume(ss);
                    }
                }
                off += len;
                if (off >= end) {
                    return;
                }
            }
        }
    }

    private static void initAccessor() {
        RichParagraphHelper.setAccessor(new RichParagraphHelper.Accessor() {
            @Override
            public List<Consumer<TextCell>> getHighlights(RichParagraph p) {
                return p.getHighlights();
            }

            @Override
            public boolean isEmpty(RichParagraph p) {
                return p.isEmpty();
            }
        });
    }

    // returns true if the paragraph is empty: no text, no Nodes.  This could be a public API.
    boolean isEmpty() {
        String s = getPlainText();
        return (s == null) ? true : (s.length() == 0);
    }

    /**
     * Creates an instance of the {@code Builder} class.
     * @return the new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Utility class for building immutable {@code RichParagraph}s.
     */
    public static class Builder {
        private ArrayList<StyledSegment> segments;
        private ArrayList<Consumer<TextCell>> highlights;
        private StyleAttributeMap paragraphAttributes;

        Builder() {
        }

        /**
         * Adds a wavy underline (typically used as a spell checker indicator) with the given color.
         * @param start the start offset
         * @param length the end offset
         * @param color the background color
         * @return this {@code Builder} instance
         */
        public Builder addWavyUnderline(int start, int length, Color color) {
            int end = start + length;
            highlights().add((cell) -> {
                cell.addWavyUnderline(start, end, color);
            });
            return this;
        }

        /**
         * Adds a wavy underline (typically used as a spell checker indicator) with the specified style name(s).
         * <p>
         * The corresponding styles should define CSS properties applicable to {@link javafx.scene.shape.Path}.
         *
         * @param start the start offset
         * @param length the end offset
         * @param css the style name(s)
         * @return this {@code Builder} instance
         * @since 25
         */
        public Builder addWavyUnderline(int start, int length, String ... css) {
            int end = start + length;
            highlights().add((cell) -> {
                cell.addWavyUnderline(start, end, css);
            });
            return this;
        }

        private List<Consumer<TextCell>> highlights() {
            if (highlights == null) {
                highlights = new ArrayList<>(4);
            }
            return highlights;
        }

        /**
         * Adds a text segment with no styling (i.e. using default style).
         * This convenience method is equivalent to calling {@code addSegment(text, StyleAttributeMap.EMPTY);}
         *
         * @param text the text to append, must not contain {@code \n}, cannot be null
         * @return this {@code Builder} instance
         */
        public Builder addSegment(String text) {
            StyledSegment seg = StyledSegment.of(text);
            segments().add(seg);
            return this;
        }

        /**
         * Appends a text segment styled with the stylesheet style names.
         * The corresponding styles should define CSS properties applicable to {@link javafx.scene.text.Text}.
         *
         * @param text non-null text string
         * @param css array of style names, cannot be null
         * @return this {@code Builder} instance
         */
        public Builder addWithStyleNames(String text, String ... css) {
            Objects.requireNonNull(text);
            Objects.requireNonNull(css);
            StyleAttributeMap a = StyleAttributeMap.fromStyles(null, css);
            addSegment(text, a);
            return this;
        }

        /**
         * Appends a text segment styled with both the inline style and the stylesheet style names.
         * The corresponding styles should define CSS properties applicable to {@link javafx.scene.text.Text}.
         *
         * @param text non-null text string
         * @param style direct style (such as {@code -fx-fill:red;}), or null
         * @param css array of style names
         * @return this {@code Builder} instance
         */
        public Builder addWithInlineAndStyleNames(String text, String style, String ... css) {
            Objects.requireNonNull(text);
            StyleAttributeMap a = StyleAttributeMap.fromStyles(style, css);
            addSegment(text, a);
            return this;
        }

        /**
         * Appends a text segment styled with the stylesheet style names.
         * The corresponding styles should define CSS properties applicable to {@link javafx.scene.text.Text}.
         *
         * @param text non-null text string
         * @param style the inline style (example {@code "-fx-fill:red;"}), or null
         * @return this {@code Builder} instance
         */
        public Builder addWithInlineStyle(String text, String style) {
            Objects.requireNonNull(text);
            StyleAttributeMap a = StyleAttributeMap.fromStyles(style);
            addSegment(text, a);
            return this;
        }

        /**
         * Adds a styled text segment.
         *
         * @param text the text to append, must not contain {@code \n}, cannot be null
         * @param attrs the styled attributes, cannot be null
         * @return this {@code Builder} instance
         */
        public Builder addSegment(String text, StyleAttributeMap attrs) {
            Objects.requireNonNull(text);
            Objects.requireNonNull(attrs);
            StyledSegment seg = StyledSegment.of(text, attrs);
            segments().add(seg);
            return this;
        }

        /**
         * Adds a styled text segment.
         * @param text the source non-null string
         * @param start the start offset of the input string
         * @param end the end offset of the input string
         * @param attrs the styled attributes
         * @return this {@code Builder} instance
         */
        public Builder addSegment(String text, int start, int end, StyleAttributeMap attrs) {
            Objects.requireNonNull(text);
            String s = text.substring(start, end);
            addSegment(s, attrs);
            return this;
        }

        /**
         * Adds a color background highlight.
         * Use translucent colors to enable multiple highlights in the same region of text.
         * @param start the start offset
         * @param length the end offset
         * @param color the background color
         * @return this {@code Builder} instance
         */
        public Builder addHighlight(int start, int length, Color color) {
            int end = start + length;
            highlights().add((cell) -> {
                cell.addHighlight(start, end, color);
            });
            return this;
        }

        /**
         * Adds a highlight with the specified style name(s).
         * Use translucent colors to enable multiple highlights in the same region of text.
         * <p>
         * The corresponding styles should define CSS properties applicable to {@link javafx.scene.shape.Path}.
         *
         * @param start the start offset
         * @param length the end offset
         * @param css the style name(s)
         * @return this {@code Builder} instance
         * @since 25
         */
        public Builder addHighlight(int start, int length, String ... css) {
            int end = start + length;
            highlights().add((cell) -> {
                cell.addHighlight(start, end, css);
            });
            return this;
        }

        /**
         * Adds an inline node.
         * <p>
         * The supplied generator must not cache or keep reference to the created Node,
         * but the created Node can keep a reference to the model or some property therein.
         * <p>
         * For example, a bidirectional binding between an inline control and some property in the model
         * would synchronize the model with all the views that use it.
         * @param generator the generator that provides the actual {@code Node}
         * @return this {@code Builder} instance
         */
        public Builder addInlineNode(Supplier<Node> generator) {
            return addInlineNode(generator, null);
        }

        /**
         * Adds an inline node.
         * <p>
         * The supplied generator must not cache or keep a reference to the created Node,
         * but the created Node can keep a reference to the model or some property therein.
         * <p>
         * For example, a bidirectional binding between an inline control and some property in the model
         * would synchronize the model with all the views that use it.
         * @param generator the generator that provides the actual {@code Node}
         * @param a the segment styles
         * @return this {@code Builder} instance
         * @since 27
         */
        public Builder addInlineNode(Supplier<Node> generator, StyleAttributeMap a) {
            StyledSegment seg = StyledSegment.ofInlineNode(generator, a);
            segments().add(seg);
            return this;
        }

        private List<StyledSegment> segments() {
            if (segments == null) {
                segments = new ArrayList<>(8);
            }
            return segments;
        }

        /**
         * Sets the paragraph attributes.
         * @param a the paragraph attributes
         * @return this {@code Builder} instance
         */
        public Builder setParagraphAttributes(StyleAttributeMap a) {
            paragraphAttributes = a;
            return this;
        }

        /**
         * Returns the number of segments currently added to the builder.
         * @return the number of segments
         * @since 26
         */
        public int getSegmentCount() {
            return (segments == null ?  0 : segments.size());
        }

        /**
         * Returns the segment at the specified index.
         * @param index the segment index
         * @return the segment
         * @throws IndexOutOfBoundsException if the index is outside of the range {@code 0 ... getSegmentCount()-1} (inclusive)
         * @since 26
         */
        public StyledSegment getSegment(int index) {
            if (segments == null) {
                throw new IndexOutOfBoundsException(index);
            }
            return segments.get(index);
        }

        /**
         * Creates an instance of immutable {@code RichParagraph} from information
         * in this {@code Builder}.
         * @return the new paragraph instance
         */
        public RichParagraph build() {
            List<Consumer<TextCell>> _highlights = highlights;
            StyleAttributeMap _paragraphAttributes = (paragraphAttributes == null ? StyleAttributeMap.EMPTY : paragraphAttributes);
            List<StyledSegment> _segments = (segments == null ? List.of() : List.copyOf(segments));

            return new RichParagraph() {
                @Override
                public StyleAttributeMap getParagraphAttributes() {
                    return _paragraphAttributes;
                }

                @Override
                public int getSegmentCount() {
                    return _segments.size();
                }

                @Override
                public StyledSegment getSegment(int index) {
                    return _segments.get(index);
                }

                @Override
                public String getPlainText() {
                    if (getSegmentCount() == 0) {
                        return "";
                    }

                    StringBuilder sb = new StringBuilder();
                    for (StyledSegment seg : _segments) {
                        sb.append(seg.getText());
                    }
                    return sb.toString();
                }

                @Override
                List<Consumer<TextCell>> getHighlights() {
                    return _highlights;
                }

                @Override
                boolean isEmpty() {
                    if (getSegmentCount() == 0) {
                        return true;
                    }
                    for (StyledSegment seg : _segments) {
                        String s = seg.getText();
                        if (s == null) {
                            // node paragraph
                            return false;
                        } else {
                            if (s.length() > 0) {
                                return false;
                            }
                        }
                    }
                    return true;
                }
            };
        }
    }
}
