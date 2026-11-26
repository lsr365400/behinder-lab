/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.parser;

import com.sun.tools.javac.parser.JavaTokenizer;
import com.sun.tools.javac.parser.ScannerFactory;
import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.parser.UnicodeReader;
import com.sun.tools.javac.util.Position;
import java.nio.CharBuffer;

public class JavadocTokenizer
extends JavaTokenizer {
    protected JavadocTokenizer(ScannerFactory scannerFactory, CharBuffer charBuffer) {
        super(scannerFactory, charBuffer);
    }

    protected JavadocTokenizer(ScannerFactory scannerFactory, char[] cArray, int n) {
        super(scannerFactory, cArray, n);
    }

    @Override
    protected Tokens.Comment processComment(int n, int n2, Tokens.Comment.CommentStyle commentStyle) {
        char[] cArray = this.reader.getRawCharacters(n, n2);
        return new JavadocComment(new DocReader(this.fac, cArray, cArray.length, n), commentStyle);
    }

    @Override
    public Position.LineMap getLineMap() {
        char[] cArray = this.reader.getRawCharacters();
        return Position.makeLineMap(cArray, cArray.length, true);
    }

    static class DocReader
    extends UnicodeReader {
        int col;
        int startPos;
        int[] pbuf = new int[128];
        int pp = 0;

        DocReader(ScannerFactory scannerFactory, char[] cArray, int n, int n2) {
            super(scannerFactory, cArray, n);
            this.startPos = n2;
        }

        @Override
        protected void convertUnicode() {
            if (this.ch == '\\' && this.unicodeConversionBp != this.bp) {
                ++this.bp;
                this.ch = this.buf[this.bp];
                ++this.col;
                if (this.ch == 'u') {
                    do {
                        ++this.bp;
                        this.ch = this.buf[this.bp];
                        ++this.col;
                    } while (this.ch == 'u');
                    int n = this.bp + 3;
                    if (n < this.buflen) {
                        int n2;
                        int n3 = n2 = this.digit(this.bp, 16);
                        while (this.bp < n && n2 >= 0) {
                            ++this.bp;
                            this.ch = this.buf[this.bp];
                            ++this.col;
                            n2 = this.digit(this.bp, 16);
                            n3 = (n3 << 4) + n2;
                        }
                        if (n2 >= 0) {
                            this.ch = (char)n3;
                            this.unicodeConversionBp = this.bp;
                            return;
                        }
                    }
                } else {
                    --this.bp;
                    this.ch = (char)92;
                    --this.col;
                }
            }
        }

        @Override
        protected void scanCommentChar() {
            this.scanChar();
            if (this.ch == '\\') {
                if (this.peekChar() == '\\' && !this.isUnicode()) {
                    this.putChar(this.ch, false);
                    ++this.bp;
                    ++this.col;
                } else {
                    this.convertUnicode();
                }
            }
        }

        @Override
        protected void scanChar() {
            ++this.bp;
            this.ch = this.buf[this.bp];
            switch (this.ch) {
                case '\r': {
                    this.col = 0;
                    break;
                }
                case '\n': {
                    if (this.bp != 0 && this.buf[this.bp - 1] == '\r') break;
                    this.col = 0;
                    break;
                }
                case '\t': {
                    this.col = this.col / 8 * 8 + 8;
                    break;
                }
                case '\\': {
                    ++this.col;
                    this.convertUnicode();
                    break;
                }
                default: {
                    ++this.col;
                }
            }
        }

        @Override
        public void putChar(char c, boolean bl) {
            if (this.pp == 0 || this.sp - this.pbuf[this.pp - 2] != this.startPos + this.bp - this.pbuf[this.pp - 1]) {
                if (this.pp + 1 >= this.pbuf.length) {
                    int[] nArray = new int[this.pbuf.length * 2];
                    System.arraycopy(this.pbuf, 0, nArray, 0, this.pbuf.length);
                    this.pbuf = nArray;
                }
                this.pbuf[this.pp] = this.sp;
                this.pbuf[this.pp + 1] = this.startPos + this.bp;
                this.pp += 2;
            }
            super.putChar(c, bl);
        }
    }

    protected static class JavadocComment
    extends JavaTokenizer.BasicComment<DocReader> {
        private String docComment = null;
        private int[] docPosns = null;

        JavadocComment(DocReader docReader, Tokens.Comment.CommentStyle commentStyle) {
            super(docReader, commentStyle);
        }

        @Override
        public String getText() {
            if (!this.scanned && this.cs == Tokens.Comment.CommentStyle.JAVADOC) {
                this.scanDocComment();
            }
            return this.docComment;
        }

        @Override
        public int getSourcePos(int n) {
            if (n == -1) {
                return -1;
            }
            if (n < 0 || n > this.docComment.length()) {
                throw new StringIndexOutOfBoundsException(String.valueOf(n));
            }
            if (this.docPosns == null) {
                return -1;
            }
            int n2 = 0;
            int n3 = this.docPosns.length;
            while (n2 < n3 - 2) {
                int n4 = (n2 + n3) / 4 * 2;
                if (this.docPosns[n4] < n) {
                    n2 = n4;
                    continue;
                }
                if (this.docPosns[n4] == n) {
                    return this.docPosns[n4 + 1];
                }
                n3 = n4;
            }
            return this.docPosns[n2 + 1] + (n - this.docPosns[n2]);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        protected void scanDocComment() {
            try {
                int n;
                boolean bl = true;
                ((DocReader)this.comment_reader).scanCommentChar();
                ((DocReader)this.comment_reader).scanCommentChar();
                while (((DocReader)this.comment_reader).bp < ((DocReader)this.comment_reader).buflen && ((DocReader)this.comment_reader).ch == '*') {
                    ((DocReader)this.comment_reader).scanCommentChar();
                }
                if (((DocReader)this.comment_reader).bp < ((DocReader)this.comment_reader).buflen && ((DocReader)this.comment_reader).ch == '/') {
                    this.docComment = "";
                    return;
                }
                if (((DocReader)this.comment_reader).bp < ((DocReader)this.comment_reader).buflen) {
                    if (((DocReader)this.comment_reader).ch == '\n') {
                        ((DocReader)this.comment_reader).scanCommentChar();
                        bl = false;
                    } else if (((DocReader)this.comment_reader).ch == '\r') {
                        ((DocReader)this.comment_reader).scanCommentChar();
                        if (((DocReader)this.comment_reader).ch == '\n') {
                            ((DocReader)this.comment_reader).scanCommentChar();
                            bl = false;
                        }
                    }
                }
                block20: while (((DocReader)this.comment_reader).bp < ((DocReader)this.comment_reader).buflen) {
                    n = ((DocReader)this.comment_reader).bp;
                    char c = ((DocReader)this.comment_reader).ch;
                    block21: while (((DocReader)this.comment_reader).bp < ((DocReader)this.comment_reader).buflen) {
                        switch (((DocReader)this.comment_reader).ch) {
                            case ' ': {
                                ((DocReader)this.comment_reader).scanCommentChar();
                                continue block21;
                            }
                            case '\t': {
                                ((DocReader)this.comment_reader).col = (((DocReader)this.comment_reader).col - 1) / 8 * 8 + 8;
                                ((DocReader)this.comment_reader).scanCommentChar();
                                continue block21;
                            }
                            case '\f': {
                                ((DocReader)this.comment_reader).col = 0;
                                ((DocReader)this.comment_reader).scanCommentChar();
                                continue block21;
                            }
                        }
                    }
                    if (((DocReader)this.comment_reader).ch == '*') {
                        do {
                            ((DocReader)this.comment_reader).scanCommentChar();
                        } while (((DocReader)this.comment_reader).ch == '*');
                        if (((DocReader)this.comment_reader).ch == '/') {
                            break;
                        }
                    } else if (!bl) {
                        ((DocReader)this.comment_reader).bp = n;
                        ((DocReader)this.comment_reader).ch = c;
                    }
                    block23: while (((DocReader)this.comment_reader).bp < ((DocReader)this.comment_reader).buflen) {
                        switch (((DocReader)this.comment_reader).ch) {
                            case '*': {
                                ((DocReader)this.comment_reader).scanCommentChar();
                                if (((DocReader)this.comment_reader).ch == '/') break block20;
                                ((DocReader)this.comment_reader).putChar('*', false);
                                continue block23;
                            }
                            case '\t': 
                            case ' ': {
                                ((DocReader)this.comment_reader).putChar(((DocReader)this.comment_reader).ch, false);
                                ((DocReader)this.comment_reader).scanCommentChar();
                                continue block23;
                            }
                            case '\f': {
                                ((DocReader)this.comment_reader).scanCommentChar();
                                break block23;
                            }
                            case '\r': {
                                ((DocReader)this.comment_reader).scanCommentChar();
                                if (((DocReader)this.comment_reader).ch != '\n') {
                                    ((DocReader)this.comment_reader).putChar('\n', false);
                                    break block23;
                                }
                            }
                            case '\n': {
                                ((DocReader)this.comment_reader).putChar(((DocReader)this.comment_reader).ch, false);
                                ((DocReader)this.comment_reader).scanCommentChar();
                                break block23;
                            }
                            default: {
                                ((DocReader)this.comment_reader).putChar(((DocReader)this.comment_reader).ch, false);
                                ((DocReader)this.comment_reader).scanCommentChar();
                                continue block23;
                            }
                        }
                    }
                    bl = false;
                }
                if (((DocReader)this.comment_reader).sp > 0) {
                    block24: for (n = ((DocReader)this.comment_reader).sp - 1; n > -1; --n) {
                        switch (((DocReader)this.comment_reader).sbuf[n]) {
                            case '*': {
                                continue block24;
                            }
                        }
                    }
                    ((DocReader)this.comment_reader).sp = n + 1;
                    this.docComment = ((DocReader)this.comment_reader).chars();
                    this.docPosns = new int[((DocReader)this.comment_reader).pp];
                    System.arraycopy(((DocReader)this.comment_reader).pbuf, 0, this.docPosns, 0, this.docPosns.length);
                } else {
                    this.docComment = "";
                }
            } finally {
                this.scanned = true;
                this.comment_reader = null;
                if (this.docComment != null && this.docComment.matches("(?sm).*^\\s*@deprecated( |$).*")) {
                    this.deprecatedFlag = true;
                }
            }
        }
    }
}

