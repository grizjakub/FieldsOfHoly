package engine;

import java.io.*;
import java.util.*;

/**
 * Loads items.json once at startup and provides random item selections.
 * No external libraries needed — parses JSON manually.
 *
 * items.json must be placed in src/engine/ (same folder as this class).
 */
public class ItemRegistry {

    private static final List<Item> ALL = load();
    private static final Random     RNG = new Random();

    // ---- Loading ----

    private static List<Item> load() {
        List<Item> items = new ArrayList<>();
        try {
            InputStream is = null;
            String[] paths = { "items.json", "/engine/items.json", "/items.json" };
            for (String path : paths) {
                is = ItemRegistry.class.getResourceAsStream(path);
                if (is != null) break;
            }

            if (is == null) {
                return items;
            }
            // ... rest of the parsing code remains the same
            String json = new String(is.readAllBytes());
            items.addAll(parseSection(json, "weapons", "weapon"));
            items.addAll(parseSection(json, "tomes",   "tome"));
            System.out.println("[ItemRegistry] Loaded " + items.size() + " items.");
        } catch (IOException e) {
            System.err.println("[ItemRegistry] Read error: " + e.getMessage());
        }
        return items;
    }

    private static List<Item> parseSection(String json, String section, String category) {
        List<Item> items = new ArrayList<>();
        int start = json.indexOf("\"" + section + "\"");
        if (start < 0) return items;
        start = json.indexOf('[', start);
        int end = closingBracket(json, start, '[', ']');
        String content = json.substring(start + 1, end);

        int depth = 0, objStart = -1;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '{') { if (depth++ == 0) objStart = i; }
            else if (c == '}') {
                if (--depth == 0 && objStart >= 0) {
                    String obj = content.substring(objStart + 1, i);
                    String id   = field(obj, "id");
                    String name = field(obj, "name");
                    String type = field(obj, "type");
                    String desc = field(obj, "description");
                    String stat = field(obj, "stat");
                    if (name != null && type != null)
                        items.add(new Item(id, name, category, type, desc, stat));
                    objStart = -1;
                }
            }
        }
        return items;
    }

    private static int closingBracket(String s, int open, char openCh, char closeCh) {
        int depth = 0;
        for (int i = open; i < s.length(); i++) {
            if (s.charAt(i) == openCh) depth++;
            else if (s.charAt(i) == closeCh && --depth == 0) return i;
        }
        return s.length() - 1;
    }

    private static String field(String obj, String key) {
        String tag = "\"" + key + "\"";
        int idx = obj.indexOf(tag);
        if (idx < 0) return null;
        int colon = obj.indexOf(':', idx + tag.length());
        int q1    = obj.indexOf('"', colon + 1);
        if (q1 < 0) return null;
        int q2    = obj.indexOf('"', q1 + 1);
        if (q2 < 0) return null;
        return obj.substring(q1 + 1, q2);
    }

    // ---- Public API ----

    /** Returns `count` distinct randomly selected items. */
    public static List<Item> getRandom(int count) {
        if (ALL.isEmpty()) return new ArrayList<>();
        List<Item> pool = new ArrayList<>(ALL);
        Collections.shuffle(pool, RNG);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }
}