package com.example.markdowndesk;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class MarkdownRenderer {
    private static final Pattern FENCE = Pattern.compile("^\\s*(```|~~~)(.*)$");
    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.+)$");
    private static final Pattern ORDERED = Pattern.compile("^\\s*(\\d+)\\.\\s+(.+)$");
    private static final Pattern UNORDERED = Pattern.compile("^\\s*[-+*]\\s+(.+)$");
    private static final Pattern TASK = Pattern.compile("^\\[([ xX])]\\s+(.*)$");
    private static final Pattern CODE_SPAN = Pattern.compile("`([^`\\n]+)`");
    private static final Pattern IMAGE = Pattern.compile("!\\[([^]\\n]*)]\\(([^)\\n]*)\\)");
    private static final Pattern LINK = Pattern.compile("(?<!!)\\[([^]\\n]+)]\\(([^)\\n]+)\\)");
    private static final Pattern AUTOLINK = Pattern.compile(
            "<((?:https?://|mailto:)[^\\s<>\\u0001\\u0002]+)>|<([a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]++@"
            + "[a-zA-Z0-9.-]++)>"
            + "|(?<![\\p{L}\\p{N}])https?://[^\\s<>\\u0001\\u0002]+");
    private static final java.util.concurrent.atomic.AtomicLong AUTOLINK_NONCE = new java.util.concurrent.atomic.AtomicLong(System.nanoTime() ^ 0x5DEECE66DL);

    private MarkdownRenderer() {
    }

    public static String render(String str, boolean z, float f) {
        return render(str, UiTheme.palette(z ? 1 : 0, z), f);
    }

    static String render(String str, UiTheme.Palette palette, float f) {
        return render(str, palette, f, ReaderTypography.defaults());
    }

    private static final Pattern FOOTNOTE_DEF = Pattern.compile("^\\[\\^([^\\s\\]]+)]:[ \\t]*(.*)$");
    private static final Pattern FOOTNOTE_REF = Pattern.compile("\\[\\^([^\\s\\]]+)]");
    private static final Pattern FOOTNOTE_MARK = Pattern.compile("\u0001FN(\\d+)\u0002");
    private static final ThreadLocal<Footnotes> FOOTNOTES = new ThreadLocal<Footnotes>();

    private static final class Footnotes {
        final java.util.HashMap<String, String[]> defs = new java.util.HashMap<String, String[]>();
        final java.util.HashSet<Integer> defLines = new java.util.HashSet<Integer>();
        final java.util.HashMap<String, Integer> numbers = new java.util.HashMap<String, Integer>();
        final ArrayList<String> order = new ArrayList<String>();
    }

    private static Footnotes scanFootnotes(String[] lines, int[] offsets) {
        Footnotes fn = new Footnotes();
        String fence = null;
        for (int i = 0; i < lines.length; i++) {
            String line = cr(lines[i]);
            if (fence != null) {
                if (line.trim().startsWith(fence)) fence = null;
                continue;
            }
            Matcher f = FENCE.matcher(line);
            if (f.matches()) {
                fence = f.group(1);
                continue;
            }
            Matcher m = FOOTNOTE_DEF.matcher(line);
            if (m.matches()) {
                fn.defLines.add(i);
                if (!fn.defs.containsKey(m.group(1))) {
                    fn.defs.put(m.group(1), new String[] {m.group(2), String.valueOf(offsets[i])});
                }
            }
        }
        return fn;
    }

    private static String footnoteSection(Footnotes fn) {
        if (fn.order.isEmpty()) return "";
        StringBuilder out = new StringBuilder("<section class=\"footnotes\"><ol>");
        for (int k = 0; k < fn.order.size(); k++) {
            String[] def = fn.defs.get(fn.order.get(k));
            out.append("<li data-source-offset=\"").append(def[1]).append("\">").append(inline(def[0])).append("</li>");
        }
        return out.append("</ol></section>").toString();
    }

    static String render(String str, UiTheme.Palette palette, float f, ReaderTypography typography) {
        FOOTNOTES.remove();
        try {
            return renderDocument(str, palette, f, typography);
        } finally {
            FOOTNOTES.remove();
        }
    }

    private static String renderDocument(String str, UiTheme.Palette palette, float f, ReaderTypography typography) {
        ReaderTypography type = typography == null ? ReaderTypography.defaults() : typography;
        boolean z = palette.dark;
        String str3 = str == null ? "" : str;
        String[] strArrSplit = str3.split("\\n", -1);
        int[] iArrLineOffsets = lineOffsets(strArrSplit);
        Footnotes footnotes = scanFootnotes(strArrSplit, iArrLineOffsets);
        if (!footnotes.defs.isEmpty()) FOOTNOTES.set(footnotes);
        StringBuilder sb = new StringBuilder(Math.max(256, str3.length() + 256));
        int i = 0;
        while (i < strArrSplit.length) {
            String strCr = cr(strArrSplit[i]);
            if (strCr.trim().isEmpty() || footnotes.defLines.contains(i)) {
                i++;
            } else {
                int i2 = iArrLineOffsets[i];
                Matcher matcher = FENCE.matcher(strCr);
                boolean z2 = true;
                if (matcher.matches()) {
                    String strGroup = matcher.group(1);
                    String strTrim = matcher.group(2).trim();
                    StringBuilder sb2 = new StringBuilder();
                    i++;
                    while (i < strArrSplit.length && !cr(strArrSplit[i]).trim().startsWith(strGroup)) {
                        if (sb2.length() > 0) {
                            sb2.append('\n');
                        }
                        sb2.append(cr(strArrSplit[i]));
                        i++;
                    }
                    if (i < strArrSplit.length) {
                        i++;
                    }
                    sb.append("<pre data-source-offset=\"").append(i2).append("\"><code");
                    if (!strTrim.isEmpty()) {
                        sb.append(" data-language=\"").append(escape(strTrim)).append("\"");
                    }
                    sb.append(">").append(escape(sb2.toString())).append("</code></pre>");
                } else {
                    Matcher matcher2 = HEADING.matcher(strCr);
                    if (matcher2.matches()) {
                        int length = matcher2.group(1).length();
                        sb.append("<h").append(length).append(" data-source-offset=\"").append(i2).append("\">").append(inline(matcher2.group(2))).append("</h").append(length).append('>');
                        i++;
                    } else if (strCr.trim().matches("([-*_])(?:\\s*\\1){2,}")) {
                        sb.append("<hr data-source-offset=\"").append(i2).append("\">");
                        i++;
                    } else {
                        int i3 = i + 1;
                        if (i3 < strArrSplit.length && strCr.contains("|") && isTableDivider(cr(strArrSplit[i3]))) {
                            List<String> listCells = cells(strCr);
                            sb.append("<div class=\"table-scroll\" data-source-offset=\"").append(i2).append("\"><table><thead><tr>");
                            Iterator<String> it = listCells.iterator();
                            while (it.hasNext()) {
                                sb.append("<th>").append(inline(it.next().trim())).append("</th>");
                            }
                            sb.append("</tr></thead><tbody>");
                            i += 2;
                            while (i < strArrSplit.length) {
                                String strCr2 = cr(strArrSplit[i]);
                                if (strCr2.trim().isEmpty() || !strCr2.contains("|") || footnotes.defLines.contains(i)) {
                                    break;
                                }
                                List<String> listCells2 = cells(strCr2);
                                sb.append("<tr>");
                                int i4 = 0;
                                while (i4 < listCells.size()) {
                                    sb.append("<td>").append(inline(i4 < listCells2.size() ? listCells2.get(i4).trim() : "")).append("</td>");
                                    i4++;
                                }
                                sb.append("</tr>");
                                i++;
                            }
                            sb.append("</tbody></table></div>");
                        } else if (strCr.matches("^\\s*>.*$")) {
                            sb.append("<blockquote data-source-offset=\"").append(i2).append("\">");
                            while (i < strArrSplit.length && cr(strArrSplit[i]).matches("^\\s*>.*$")) {
                                if (!z2) {
                                    sb.append("<br>");
                                }
                                sb.append(inline(cr(strArrSplit[i]).replaceFirst("^\\s*>\\s?", "")));
                                i++;
                                z2 = false;
                            }
                            sb.append("</blockquote>");
                        } else {
                            Matcher matcher3 = UNORDERED.matcher(strCr);
                            Matcher matcher4 = ORDERED.matcher(strCr);
                            if (matcher3.matches() || matcher4.matches()) {
                                // Indentation is measured in visual columns, with tabs advancing
                                // to the next four-column stop. Only contiguous list lines join.
                                ArrayList<ListFrame> lists = new ArrayList<>();
                                while (i < strArrSplit.length) {
                                    String line = cr(strArrSplit[i]);
                                    Matcher unordered = UNORDERED.matcher(line);
                                    Matcher ordered = ORDERED.matcher(line);
                                    boolean isUnordered = unordered.matches();
                                    boolean isOrdered = ordered.matches();
                                    if (!isUnordered && !isOrdered) break;
                                    int indent = listIndent(line);
                                    while (!lists.isEmpty() && indent < lists.get(lists.size() - 1).indent) {
                                        closeList(sb, lists.remove(lists.size() - 1));
                                    }
                                    if (!lists.isEmpty()) {
                                        ListFrame current = lists.get(lists.size() - 1);
                                        if (indent == current.indent && current.ordered == isOrdered) {
                                            sb.append("</li>");
                                        } else if (indent == current.indent) {
                                            closeList(sb, lists.remove(lists.size() - 1));
                                        }
                                    }
                                    if (lists.isEmpty() || indent > lists.get(lists.size() - 1).indent) {
                                        openList(sb, lists, indent, isOrdered, iArrLineOffsets[i]);
                                    }
                                    String item = isOrdered ? ordered.group(2) : unordered.group(1);
                                    Matcher task = TASK.matcher(item);
                                    sb.append("<li>");
                                    if (task.matches()) {
                                        sb.append("<input type=\"checkbox\" disabled");
                                        if (!task.group(1).equals(" ")) sb.append(" checked");
                                        sb.append("> ").append(inline(task.group(2)));
                                    } else {
                                        sb.append(inline(item));
                                    }
                                    i++;
                                }
                                while (!lists.isEmpty()) closeList(sb, lists.remove(lists.size() - 1));
                            } else {
                                StringBuilder sb3 = new StringBuilder();
                                while (i < strArrSplit.length) {
                                    String strCr3 = cr(strArrSplit[i]);
                                    if (strCr3.trim().isEmpty() || (sb3.length() > 0 && (startsBlock(strArrSplit, i) || footnotes.defLines.contains(i)))) {
                                        break;
                                    }
                                    if (sb3.length() > 0) {
                                        sb3.append("<br>");
                                    }
                                    sb3.append(inline(strCr3));
                                    i++;
                                }
                                sb.append("<p data-source-offset=\"").append(i2).append("\">").append((CharSequence) sb3).append("</p>");
                            }
                        }
                    }
                }
            }
        }
        String footnoteHtml = footnoteSection(footnotes);
        sb.append(footnoteHtml);
        String strCss = css(palette.canvas);
        String strCss2 = css(palette.text);
        String strCss3 = css(palette.muted);
        String strCss4 = css(palette.code);
        String strCss5 = css(palette.border);
        String strCss6 = css(palette.accent);
        String strCss7 = css(UiTheme.readableForeground(palette.accent, palette.canvas));
        String strCss8 = css(UiTheme.readableForeground(palette.accent, palette.code));
        String strCss9 = css(UiTheme.readableForeground(palette.muted, palette.code));
        float fMax = Math.max(12.0f, Math.min(f, 32.0f));
        float h1 = Math.max(28.0f, Math.min(fMax * 1.36f, 34.0f));
        float h2 = Math.max(24.0f, Math.min(fMax * 1.22f, 29.0f));
        float h3 = Math.max(21.0f, Math.min(fMax * 1.12f, 25.0f));
        return "<!doctype html><html><head><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><style>html{color-scheme:" + (z ? "dark" : "light") + ";scroll-behavior:auto;background:" + strCss + ";-webkit-text-size-adjust:100%}body{box-sizing:border-box;max-width:" + type.measurePx + "px;margin:0 auto;padding:38px " + type.horizontalMarginPx + "px 28px;background:" + strCss + ";color:" + strCss2 + ";font-family:" + type.family.css + ";font-size:" + String.format(Locale.ROOT, "%.1f", Float.valueOf(fMax)) + "px;line-height:" + ReaderTypography.cssNumber(type.lineHeight) + ";overflow-wrap:anywhere;-webkit-font-smoothing:antialiased;-webkit-text-size-adjust:100%}[data-source-offset]{scroll-margin-top:24px;border-radius:5px;transition:background .15s ease}h1,h2,h3,h4,h5,h6{font-family:system-ui,sans-serif;letter-spacing:-.018em;line-height:1.16;margin:1.6em 0 .55em}h1{font-size:" + String.format(Locale.ROOT, "%.1f", Float.valueOf(h1)) + "px;margin-top:.35em}h2{font-size:" + String.format(Locale.ROOT, "%.1f", Float.valueOf(h2)) + "px;border-bottom:1px solid " + strCss5 + ";padding-bottom:.28em}h3{font-size:" + String.format(Locale.ROOT, "%.1f", Float.valueOf(h3)) + "px}p{margin:" + (type.paragraphGapEm == .9f ? ".9" : ReaderTypography.cssNumber(type.paragraphGapEm)) + "em 0}a,.link{color:" + strCss7 + "}blockquote{margin:1em 0;padding:.15em 1em;border-left:4px solid " + strCss6 + ";color:" + strCss3 + "}pre{background:" + strCss4 + ";padding:18px;border:1px solid " + strCss5 + ";border-radius:14px;overflow-x:auto;white-space:pre;line-height:1.5}code{font-family:'SFMono-Regular',Consolas,monospace;background:" + strCss4 + ";padding:.12em .34em;border-radius:5px;font-size:.9em}pre code{padding:0}blockquote code{color:" + strCss9 + "}th a,th .link,a code,.link code{color:" + strCss8 + "}table{border-collapse:separate;border-spacing:0;min-width:100%;border:1px solid " + strCss5 + ";border-radius:12px;overflow:hidden}th,td{border-right:1px solid " + strCss5 + ";border-bottom:1px solid " + strCss5 + ";padding:10px 12px;text-align:left;white-space:nowrap}th{background:" + strCss4 + ";font-family:system-ui,sans-serif}tr:last-child td{border-bottom:0}th:last-child,td:last-child{border-right:0}.table-scroll{overflow-x:auto;margin:1.2em 0}.table-scroll[data-overflow]::before{content:\"↔ Scroll sideways\";display:block;position:sticky;left:0;width:fit-content;max-width:100%;font:.8em system-ui,sans-serif;padding:0 0 .45em;color:inherit}.table-scroll:focus-visible{outline:2px solid currentColor;outline-offset:3px}@media print{.table-scroll[data-overflow]::before{display:none}}ul,ol{padding-left:1.5em}li{margin:.25em 0}hr{border:0;border-top:1px solid " + strCss5 + ";margin:1.6em 0}.blocked-image{color:" + strCss3 + ";font-style:italic}th .blocked-image{color:" + strCss9 + "}" + (footnoteHtml.isEmpty() ? "" : "sup.footnote-ref{font-size:.75em;line-height:0;color:" + strCss7 + "}.footnotes{margin-top:2.2em;padding-top:.7em;border-top:1px solid " + strCss5 + ";font-size:.85em;color:" + strCss3 + "}.footnotes ol{margin:.4em 0;padding-left:1.6em}.footnotes li{margin:.35em 0}") + "</style></head><body>" + String.valueOf(sb) + tableScrollScript() + syncScript() + (footnoteHtml.isEmpty() ? "" : footnoteSyncScript()) + "</body></html>";
    }

    private static final class ListFrame {
        final int indent;
        final boolean ordered;
        ListFrame(int indent, boolean ordered) {
            this.indent = indent;
            this.ordered = ordered;
        }
    }

    private static int listIndent(String line) {
        int columns = 0;
        for (int j = 0; j < line.length(); j++) {
            char c = line.charAt(j);
            if (c == '\t') columns += 4 - columns % 4;
            else if (Character.isWhitespace(c)) columns++;
            else break;
        }
        return columns;
    }

    private static void openList(StringBuilder html, List<ListFrame> lists, int indent, boolean ordered, int sourceOffset) {
        html.append(ordered ? "<ol" : "<ul");
        if (lists.isEmpty()) html.append(" data-source-offset=\"").append(sourceOffset).append('"');
        html.append('>');
        lists.add(new ListFrame(indent, ordered));
    }

    private static void closeList(StringBuilder html, ListFrame list) {
        html.append("</li>").append(list.ordered ? "</ol>" : "</ul>");
    }

    private static int[] lineOffsets(String[] strArr) {
        int[] iArr = new int[strArr.length];
        int i = 0;
        int length = 0;
        while (i < strArr.length) {
            iArr[i] = length;
            length += strArr[i].length();
            i++;
            if (i < strArr.length) {
                length++;
            }
        }
        return iArr;
    }

    private static String footnoteSyncScript() {
        return "<script>(function(){function blocks(){return Array.prototype.slice.call(document.querySelectorAll('[data-source-offset]'));}window.mdScrollToSource=function(off){var b=blocks(),best=null,bn=-1;for(var i=0;i<b.length;i++){var n=parseInt(b[i].dataset.sourceOffset||'0',10);if(n<=off&&n>bn){best=b[i];bn=n;}}if(!best&&b.length)best=b[0];if(best)window.scrollTo(0,Math.max(0,best.offsetTop-16));};})();</script>";
    }

    // Measure rendered tables rather than guessing from Markdown column counts.
    // Generated content does not enter note/quote text offsets or exported source.
    private static String tableScrollScript() {
        return "<script>(function(){var tables=Array.prototype.slice.call(document.querySelectorAll('.table-scroll'));if(!tables.length)return;function update(){tables.forEach(function(box){var overflow=box.scrollWidth>box.clientWidth+1;if(overflow){box.setAttribute('data-overflow','true');box.setAttribute('tabindex','0');box.setAttribute('role','region');box.setAttribute('aria-label','Table: scroll sideways to see all columns');}else{['data-overflow','tabindex','role','aria-label'].forEach(function(name){box.removeAttribute(name);});}});}update();window.addEventListener('resize',update);window.addEventListener('load',update);if(window.ResizeObserver){var observer=new ResizeObserver(update);tables.forEach(function(box){observer.observe(box);observer.observe(box.querySelector('table'));});}if(document.fonts&&document.fonts.ready)document.fonts.ready.then(update);})();</script>";
    }

    private static String syncScript() {
        return "<script>(function(){function blocks(){return Array.prototype.slice.call(document.querySelectorAll('[data-source-offset]'));}window.mdScrollToSource=function(off){var b=blocks(),best=null;for(var i=0;i<b.length;i++){var n=parseInt(b[i].dataset.sourceOffset||'0',10);if(n<=off)best=b[i];else break;}if(!best&&b.length)best=b[0];if(best)window.scrollTo(0,Math.max(0,best.offsetTop-16));};window.mdSourceAtViewport=function(){var b=blocks(),y=window.scrollY+24,best=b.length?b[0]:null;for(var i=0;i<b.length;i++){if(b[i].offsetTop<=y)best=b[i];else break;}return best?parseInt(best.dataset.sourceOffset||'0',10):0;};document.addEventListener('click',function(e){if(e.target.classList&&e.target.classList.contains('table-scroll'))return;if(e.target.closest&&e.target.closest('a'))return;var n=e.target.closest?e.target.closest('[data-source-offset]'):null;if(n){location.href='mdsrc:'+n.dataset.sourceOffset;e.preventDefault();}},false);})();</script>";
    }

    private static boolean startsBlock(String[] strArr, int i) {
        String strCr = cr(strArr[i]);
        if (strCr.trim().isEmpty() || FENCE.matcher(strCr).matches() || HEADING.matcher(strCr).matches() || UNORDERED.matcher(strCr).matches() || ORDERED.matcher(strCr).matches() || strCr.matches("^\\s*>.*$")) {
            return true;
        }
        int i2 = i + 1;
        return i2 < strArr.length && strCr.contains("|") && isTableDivider(cr(strArr[i2]));
    }

    // Same short-line grammar as the former divider regex, scanned without
    // recursive regex groups so wide tables cannot exhaust the Java stack.
    private static boolean isTableDivider(String line) {
        int at = skipDividerSpace(line, 0);
        if (at < line.length() && line.charAt(at) == '|') at++;
        at = dividerCellEnd(line, skipDividerSpace(line, at));
        if (at < 0) return false;
        at = skipDividerSpace(line, at);
        int separators = 0;
        while (at < line.length() && line.charAt(at) == '|') {
            int next = skipDividerSpace(line, at + 1);
            // One final pipe is allowed only after at least two cells.
            if (next == line.length()) return separators > 0;
            int end = dividerCellEnd(line, next);
            if (end < 0) return false;
            separators++;
            at = skipDividerSpace(line, end);
        }
        return separators > 0 && at == line.length();
    }

    private static int dividerCellEnd(String line, int at) {
        if (at < line.length() && line.charAt(at) == ':') at++;
        int dashStart = at;
        while (at < line.length() && line.charAt(at) == '-') at++;
        if (at - dashStart < 3) return -1;
        if (at < line.length() && line.charAt(at) == ':') at++;
        return at;
    }

    private static int skipDividerSpace(String line, int at) {
        while (at < line.length()) {
            char c = line.charAt(at);
            // Java Pattern's default ASCII \s character class.
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r' && c != '\f' && c != '\u000b') break;
            at++;
        }
        return at;
    }

    private static List<String> cells(String str) {
        String text = str.trim();
        if (text.startsWith("|")) text = text.substring(1);
        if (text.endsWith("|") && !isEscaped(text, text.length() - 1)) text = text.substring(0, text.length() - 1);
        ArrayList<String> cells = new ArrayList<String>();
        StringBuilder cell = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) {
                if (c == '|') cell.append('|');
                else { cell.append('\\'); cell.append(c); }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '|') {
                cells.add(cell.toString());
                cell.setLength(0);
            } else {
                cell.append(c);
            }
        }
        if (escaped) cell.append('\\');
        cells.add(cell.toString());
        return cells;
    }

    private static boolean isEscaped(String text, int index) {
        int slashes = 0;
        for (int i = index - 1; i >= 0 && text.charAt(i) == '\\'; i--) slashes++;
        return (slashes & 1) == 1;
    }

    private static String inline(String source) {
        ArrayList<String> protectedFragments = new ArrayList<String>();
        String text = protectBackslashEscapes(source, protectedFragments);

        ArrayList<String> codeFragments = new ArrayList<String>();
        Matcher code = CODE_SPAN.matcher(text);
        StringBuffer codeBuffer = new StringBuffer();
        while (code.find()) {
            int index = codeFragments.size();
            codeFragments.add("<code>" + escape(code.group(1)) + "</code>");
            code.appendReplacement(codeBuffer, Matcher.quoteReplacement("\u0001CODE" + index + "\u0002"));
        }
        code.appendTail(codeBuffer);
        Footnotes fn = FOOTNOTES.get();
        if (fn != null && codeBuffer.indexOf("[^") >= 0) {
            Matcher ref = FOOTNOTE_REF.matcher(codeBuffer.toString());
            StringBuffer refBuffer = new StringBuffer();
            while (ref.find()) {
                String label = ref.group(1);
                if (!fn.defs.containsKey(label)) {
                    ref.appendReplacement(refBuffer, Matcher.quoteReplacement(ref.group()));
                    continue;
                }
                Integer number = fn.numbers.get(label);
                if (number == null) {
                    fn.order.add(label);
                    number = fn.order.size();
                    fn.numbers.put(label, number);
                }
                ref.appendReplacement(refBuffer, Matcher.quoteReplacement("\u0001FN" + number + "\u0002"));
            }
            ref.appendTail(refBuffer);
            codeBuffer = refBuffer;
        }

        ArrayList<String> autolinks = new ArrayList<String>();
        // Per-render unforgeable placeholder prefix: author text cannot guess or contain it.
        String autolinkPrefix = null;
        if (codeBuffer.indexOf("http") >= 0 || codeBuffer.indexOf("mailto:") >= 0 || codeBuffer.indexOf("@") >= 0) {
            do {
                long n = AUTOLINK_NONCE.addAndGet(0x9E3779B97F4A7C15L);
                n ^= (n >>> 29) * 0xBF58476D1CE4E5B9L;
                autolinkPrefix = "\u0001AL" + Long.toHexString(n) + "x";
            } while (codeBuffer.indexOf(autolinkPrefix) >= 0);
        }
        codeBuffer = protectAutolinks(codeBuffer.toString(), autolinks, autolinkPrefix);

        Matcher image = IMAGE.matcher(escape(codeBuffer.toString()));
        StringBuffer imageBuffer = new StringBuffer();
        while (image.find()) {
            image.appendReplacement(imageBuffer, Matcher.quoteReplacement("<span class=\"blocked-image\">🖼 " + (image.group(1).isEmpty() ? "Image" : image.group(1)) + " (remote image blocked)</span>"));
        }
        image.appendTail(imageBuffer);

        Matcher link = LINK.matcher(imageBuffer.toString());
        StringBuffer linkBuffer = new StringBuffer();
        while (link.find()) {
            String href = link.group(2).trim();
            String rendered;
            if (href.startsWith("https://") || href.startsWith("http://") || href.startsWith("mailto:")
                    || com.example.markdowndesk.workspace.WorkspaceDeepLinks.isInternalLink(href)) {
                rendered = "<a href=\"" + href + "\">" + link.group(1) + "</a>";
            } else {
                rendered = "<span class=\"link\">" + link.group(1) + "</span>";
            }
            link.appendReplacement(linkBuffer, Matcher.quoteReplacement(rendered));
        }
        link.appendTail(linkBuffer);

        String rendered = linkBuffer.toString()
                .replaceAll("~~([^~\\n]+)~~", "<del>$1</del>")
                .replaceAll("\\*\\*([^*\\n]+)\\*\\*", "<strong>$1</strong>")
                .replaceAll("(?<![\\p{L}\\p{N}_])__([^_\\n]+)__(?![\\p{L}\\p{N}_])", "<strong>$1</strong>")
                .replaceAll("(?<!\\*)\\*([^*\\n]+)\\*(?!\\*)", "<em>$1</em>")
                .replaceAll("(?<![\\p{L}\\p{N}_])_([^_\\n]+)_(?![\\p{L}\\p{N}_])", "<em>$1</em>");

        if (!autolinks.isEmpty()) {
            Matcher mark = Pattern.compile(Pattern.quote(autolinkPrefix) + "(\\d+)\u0002").matcher(rendered);
            StringBuffer markBuffer = new StringBuffer();
            while (mark.find()) {
                mark.appendReplacement(markBuffer, Matcher.quoteReplacement(autolinks.get(Integer.parseInt(mark.group(1)))));
            }
            mark.appendTail(markBuffer);
            rendered = markBuffer.toString();
        }
        for (int i = 0; i < codeFragments.size(); i++) {
            rendered = rendered.replace("\u0001CODE" + i + "\u0002", codeFragments.get(i));
        }
        if (fn != null) {
            rendered = FOOTNOTE_MARK.matcher(rendered).replaceAll("<sup class=\"footnote-ref\">$1</sup>");
        }
        for (int i = 0; i < protectedFragments.size(); i++) {
            rendered = rendered.replace("\u0001ESC" + i + "\u0002", protectedFragments.get(i));
        }
        return rendered;
    }

    /**
     * GFM-style autolinks: bare http(s) URLs and angle-bracket http(s)/mailto autolinks become
     * placeholders holding safe, escaped anchors. Explicit links/images are left untouched.
     */
    private static StringBuffer protectAutolinks(String text, List<String> autolinks, String prefix) {
        StringBuffer out = new StringBuffer(text.length());
        if (text.indexOf("http") < 0 && text.indexOf("mailto:") < 0 && text.indexOf('@') < 0) return out.append(text);
        ArrayList<int[]> skip = new ArrayList<int[]>();
        for (Pattern p : new Pattern[] {IMAGE, LINK}) {
            Matcher m = p.matcher(text);
            while (m.find()) skip.add(new int[] {m.start(), m.end()});
        }
        Matcher m = AUTOLINK.matcher(text);
        int last = 0;
        while (m.find()) {
            int start = m.start();
            boolean inside = false;
            for (int[] r : skip) {
                if (start >= r[0] && start < r[1]) { inside = true; break; }
            }
            if (inside) continue;
            String url;
            int end;
            if (m.group(2) != null) {
                if (!validEmailDomain(m.group(2))) continue;
                String addr = escape(m.group(2));
                int index = autolinks.size();
                autolinks.add("<a href=\"mailto:" + addr + "\">" + addr + "</a>");
                out.append(text, last, start).append(prefix).append(index).append('\u0002');
                last = m.end();
                continue;
            }
            if (m.group(1) != null) {
                url = m.group(1);
                end = m.end();
                if (url.endsWith("://") || url.equals("mailto:")) continue;
            } else {
                url = trimAutolink(m.group());
                if (url.length() <= url.indexOf("://") + 3) continue;
                end = start + url.length();
            }
            String safe = escape(url);
            int index = autolinks.size();
            autolinks.add("<a href=\"" + safe + "\">" + safe + "</a>");
            out.append(text, last, start).append(prefix).append(index).append('\u0002');
            last = end;
        }
        return out.append(text, last, text.length());
    }

    /** Flat, non-recursive check of the domain part of an email autolink (labels of 1-63 alnum/hyphen, no edge hyphens). */
    private static boolean validEmailDomain(String addr) {
        int i = addr.indexOf('@') + 1;
        int n = addr.length();
        if (i <= 0 || i >= n) return false;
        int labelStart = i;
        for (int k = i; k <= n; k++) {
            if (k == n || addr.charAt(k) == '.') {
                int len = k - labelStart;
                if (len < 1 || len > 63) return false;
                if (addr.charAt(labelStart) == '-' || addr.charAt(k - 1) == '-') return false;
                labelStart = k + 1;
            }
        }
        return true;
    }

    private static String trimAutolink(String url) {
        int end = url.length();
        int open = 0, close = 0;
        boolean countsReady = false;
        while (end > 0) {
            char c = url.charAt(end - 1);
            if ("?!.,:;*_~'\"".indexOf(c) >= 0) {
                end--;
            } else if (c == ')') {
                if (!countsReady) {
                    for (int i = 0; i < end; i++) {
                        char x = url.charAt(i);
                        if (x == '(') open++;
                        else if (x == ')') close++;
                    }
                    countsReady = true;
                }
                if (close > open) { end--; close--; }
                else break;
            } else {
                break;
            }
        }
        return url.substring(0, end);
    }

    private static String protectBackslashEscapes(String source, List<String> protectedFragments) {
        StringBuilder out = new StringBuilder(source.length());
        String escapable = "\\`*_{}[]()#+-.!|>~";
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '\\' && i + 1 < source.length() && escapable.indexOf(source.charAt(i + 1)) >= 0) {
                char literal = source.charAt(++i);
                int index = protectedFragments.size();
                protectedFragments.add(escape(Character.toString(literal)));
                out.append('\u0001').append("ESC").append(index).append('\u0002');
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String escape(String str) {
        return str.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String css(int i) {
        return String.format(Locale.ROOT, "#%06X", Integer.valueOf(i & 16777215));
    }

    private static String cr(String str) {
        return str.endsWith("\r") ? str.substring(0, str.length() - 1) : str;
    }
}
