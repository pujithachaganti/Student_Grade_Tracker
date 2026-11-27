import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Small JSON reader/writer for the simple web API payloads (no external libraries needed). */
final class Json {
    private Json() { }
    static Object parse(String input) { Parser parser = new Parser(input); Object result = parser.value(); parser.space(); if (parser.pos != input.length()) throw new IllegalArgumentException("Unexpected JSON content."); return result; }
    static String stringify(Object value) {
        if (value == null) return "null";
        if (value instanceof String) return quote((String) value);
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map) {
            StringBuilder out = new StringBuilder("{"); boolean first = true;
            for (Object raw : ((Map<?, ?>) value).entrySet()) { Map.Entry<?, ?> entry = (Map.Entry<?, ?>) raw; if (!first) out.append(','); first = false; out.append(quote(String.valueOf(entry.getKey()))).append(':').append(stringify(entry.getValue())); }
            return out.append('}').toString();
        }
        if (value instanceof Iterable) { StringBuilder out = new StringBuilder("["); boolean first = true; for (Object item : (Iterable<?>) value) { if (!first) out.append(','); first = false; out.append(stringify(item)); } return out.append(']').toString(); }
        return quote(value.toString());
    }
    private static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : text.toCharArray()) { switch (c) { case '"': out.append("\\\""); break; case '\\': out.append("\\\\"); break; case '\n': out.append("\\n"); break; case '\r': out.append("\\r"); break; case '\t': out.append("\\t"); break; default: if (c < 32) out.append(String.format("\\u%04x", (int)c)); else out.append(c); } }
        return out.append('"').toString();
    }
    private static final class Parser {
        final String text; int pos;
        Parser(String text) { this.text = text; }
        void space() { while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) pos++; }
        Object value() {
            space(); if (pos >= text.length()) throw new IllegalArgumentException("Empty JSON."); char c = text.charAt(pos);
            if (c == '{') return object(); if (c == '[') return array(); if (c == '"') return string();
            if (text.startsWith("true", pos)) { pos += 4; return true; } if (text.startsWith("false", pos)) { pos += 5; return false; } if (text.startsWith("null", pos)) { pos += 4; return null; }
            int start = pos; if (c == '-') pos++; while (pos < text.length() && (Character.isDigit(text.charAt(pos)) || text.charAt(pos) == '.')) pos++; if (start == pos) throw new IllegalArgumentException("Invalid JSON value."); return Double.valueOf(text.substring(start, pos));
        }
        Map<String,Object> object() { Map<String,Object> map = new LinkedHashMap<>(); pos++; space(); if (take('}')) return map; do { space(); if (pos >= text.length() || text.charAt(pos) != '"') throw new IllegalArgumentException("Expected a key."); String key = string(); space(); expect(':'); map.put(key, value()); space(); if (take('}')) return map; expect(','); } while (true); }
        List<Object> array() { List<Object> list = new ArrayList<>(); pos++; space(); if (take(']')) return list; do { list.add(value()); space(); if (take(']')) return list; expect(','); } while (true); }
        String string() { expect('"'); StringBuilder out = new StringBuilder(); while (pos < text.length()) { char c = text.charAt(pos++); if (c == '"') return out.toString(); if (c == '\\') { if (pos >= text.length()) break; char e = text.charAt(pos++); switch (e) { case '"': case '\\': case '/': out.append(e); break; case 'b': out.append('\b'); break; case 'f': out.append('\f'); break; case 'n': out.append('\n'); break; case 'r': out.append('\r'); break; case 't': out.append('\t'); break; case 'u': if (pos + 4 > text.length()) throw new IllegalArgumentException("Invalid unicode escape."); out.append((char)Integer.parseInt(text.substring(pos, pos + 4), 16)); pos += 4; break; default: throw new IllegalArgumentException("Invalid escape."); } } else out.append(c); } throw new IllegalArgumentException("Unclosed string."); }
        boolean take(char c) { if (pos < text.length() && text.charAt(pos) == c) { pos++; return true; } return false; }
        void expect(char c) { space(); if (!take(c)) throw new IllegalArgumentException("Expected '" + c + "'."); }
    }
}
