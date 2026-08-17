package io.imply.lumi;

import java.util.ArrayList;
import java.util.List;

/**
 * High-performance, zero-dependency JSON parser optimized for Druid SQL array-format responses.
 * Performs a single streaming pass without intermediate row string allocations.
 */
public class SimpleJson {

    public static List<List<Object>> parse2DArray(String json) {
        List<List<Object>> result = new ArrayList<>();
        if (json == null) return result;

        int len = json.length();
        int i = 0;

        // Skip leading whitespace to outer '['
        while (i < len && json.charAt(i) != '[') i++;
        if (i >= len) return result;
        i++; // skip outer '['

        while (i < len) {
            // Skip whitespace and commas
            while (i < len && (json.charAt(i) == ' ' || json.charAt(i) == ',' ||
                               json.charAt(i) == '\t' || json.charAt(i) == '\n' || json.charAt(i) == '\r')) {
                i++;
            }
            if (i >= len || json.charAt(i) == ']') break;

            if (json.charAt(i) == '[') {
                i++; // skip inner '['
                List<Object> row = new ArrayList<>();
                while (i < len) {
                    while (i < len && (json.charAt(i) == ' ' || json.charAt(i) == ',' ||
                                       json.charAt(i) == '\t' || json.charAt(i) == '\n' || json.charAt(i) == '\r')) {
                        i++;
                    }
                    if (i >= len || json.charAt(i) == ']') {
                        if (i < len) i++; // skip inner ']'
                        break;
                    }

                    char c = json.charAt(i);
                    if (c == '"') {
                        // String value
                        i++; // skip opening quote
                        StringBuilder sb = new StringBuilder();
                        while (i < len) {
                            char ch = json.charAt(i);
                            if (ch == '\\' && i + 1 < len) {
                                char next = json.charAt(i + 1);
                                switch (next) {
                                    case '"':  sb.append('"'); break;
                                    case '\\': sb.append('\\'); break;
                                    case '/':  sb.append('/'); break;
                                    case 'b':  sb.append('\b'); break;
                                    case 'f':  sb.append('\f'); break;
                                    case 'n':  sb.append('\n'); break;
                                    case 'r':  sb.append('\r'); break;
                                    case 't':  sb.append('\t'); break;
                                    case 'u':
                                        if (i + 5 < len) {
                                            try {
                                                int code = Integer.parseInt(json.substring(i + 2, i + 6), 16);
                                                sb.append((char) code);
                                                i += 4;
                                            } catch (NumberFormatException ignored) {
                                                sb.append("\\u");
                                            }
                                        }
                                        break;
                                    default:   sb.append(next); break;
                                }
                                i += 2;
                            } else if (ch == '"') {
                                i++; // skip closing quote
                                break;
                            } else {
                                sb.append(ch);
                                i++;
                            }
                        }
                        row.add(sb.toString());
                    } else if (c == '{' || c == '[') {
                        // Nested JSON object / array -> skip & capture as string
                        int start = i;
                        int depth = 0;
                        boolean inStr = false;
                        char open = c;
                        char close = (c == '{') ? '}' : ']';
                        while (i < len) {
                            char ch = json.charAt(i);
                            if (ch == '"' && (i == start || json.charAt(i - 1) != '\\')) {
                                inStr = !inStr;
                            } else if (!inStr) {
                                if (ch == open) depth++;
                                else if (ch == close) {
                                    depth--;
                                    if (depth == 0) { i++; break; }
                                }
                            }
                            i++;
                        }
                        row.add(json.substring(start, i));
                    } else {
                        // Number, boolean, null
                        int start = i;
                        while (i < len && json.charAt(i) != ',' && json.charAt(i) != ']' &&
                               json.charAt(i) != '}' && !Character.isWhitespace(json.charAt(i))) {
                            i++;
                        }
                        String token = json.substring(start, i).trim();
                        if ("null".equalsIgnoreCase(token)) {
                            row.add(null);
                        } else if ("true".equalsIgnoreCase(token)) {
                            row.add(Boolean.TRUE);
                        } else if ("false".equalsIgnoreCase(token)) {
                            row.add(Boolean.FALSE);
                        } else {
                            try {
                                if (token.contains(".") || token.contains("e") || token.contains("E")) {
                                    row.add(Double.parseDouble(token));
                                } else {
                                    row.add(Long.parseLong(token));
                                }
                            } catch (NumberFormatException e) {
                                row.add(token);
                            }
                        }
                    }
                }
                result.add(row);
            } else {
                i++;
            }
        }
        return result;
    }

    public static String quote(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder(s.length() + 16);
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                case '\b': sb.append("\\b");  break;
                case '\f': sb.append("\\f");  break;
                default:   sb.append(c);      break;
            }
        }
        sb.append('"');
        return sb.toString();
    }
}
