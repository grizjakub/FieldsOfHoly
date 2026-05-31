package engine;

import java.awt.*;
import java.util.List;

/**
 * Renders the level-up upgrade choice screen.
 * Shows 3 item cards side by side — player picks with mouse click or [1][2][3].
 */
public class UpgradeScreen {

    private List<Item> choices;
    private int hoveredIndex = -1;

    /** Call this each time the upgrade screen is triggered to get fresh random items. */
    public void refresh() {
        choices      = ItemRegistry.getRandom(3);
        hoveredIndex = -1;
    }

    public List<Item> getChoices() { return choices; }

    // ---- Mouse support ----

    public void updateHover(Point p, int W, int H) {
        if (choices == null) return;
        Rectangle[] rects = cardRects(W, H);
        hoveredIndex = -1;
        for (int i = 0; i < rects.length; i++)
            if (rects[i].contains(p)) { hoveredIndex = i; break; }
    }

    /** Returns the index (0-2) of the card clicked, or -1 if none. */
    public int getClickedIndex(Point p, int W, int H) {
        if (choices == null) return -1;
        Rectangle[] rects = cardRects(W, H);
        for (int i = 0; i < rects.length; i++)
            if (rects[i].contains(p)) return i;
        return -1;
    }

    // ---- Rendering ----

    public void draw(Graphics2D g, int W, int H) {
        if (choices == null || choices.isEmpty()) return;

        // Dark overlay
        g.setColor(new Color(0, 0, 0, 210));
        g.fillRect(0, 0, W, H);

        // Header
        g.setFont(new Font("Serif", Font.BOLD, H / 13));
        g.setColor(new Color(255, 215, 60));
        drawCentered(g, "LEVEL UP!", H / 7, W);

        g.setFont(new Font("Serif", Font.PLAIN, H / 30));
        g.setColor(new Color(190, 190, 200));
        drawCentered(g, "Choose your reward  —  click or press  [1]  [2]  [3]", H / 7 + H / 17, W);

        // Cards
        Rectangle[] rects = cardRects(W, H);
        for (int i = 0; i < choices.size(); i++)
            drawCard(g, choices.get(i), rects[i], i + 1, i == hoveredIndex);
    }

    private void drawCard(Graphics2D g, Item item, Rectangle r, int num, boolean hovered) {
        // Medieval Background (Leather/Dark Wood tones)
        g.setColor(hovered ? new Color(70, 45, 25, 245) : new Color(45, 30, 20, 240));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 15, 15);

        // Medieval Border (Gold/Brass)
        g.setColor(hovered ? new Color(230, 190, 70) : new Color(150, 110, 40));
        g.setStroke(new BasicStroke(hovered ? 4.0f : 2.0f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 15, 15);
        g.setStroke(new BasicStroke(1f));

        int pad  = r.width / 12; // Zvětšený padding, aby text nebyl nalepený na okrajích
        int tx   = r.x + pad;
        int maxW = r.width - pad * 2;
        int y    = r.y + pad + 5;

        // Number badge
        g.setFont(new Font("Serif", Font.BOLD, r.height / 10));
        g.setColor(hovered ? new Color(255, 220, 100) : new Color(180, 150, 80));
        String numStr = "[" + num + "]";
        g.drawString(numStr, r.x + r.width - pad - g.getFontMetrics().stringWidth(numStr), y + r.height / 14);

        // Badges
        y += r.height / 12;
        y = drawBadge(g, item.category.toUpperCase(), tx, y, categoryColor(item.category));
        drawBadge(g, item.type, tx + r.width / 3, y - r.height / 14, typeColor(item.type));
        y += r.height / 18;

        // Divider (Gold line)
        g.setColor(new Color(120, 90, 40));
        g.fillRect(tx, y, maxW, 2);
        y += r.height / 12;

        // --- OPRAVA: Dynamické zmenšování dlouhých názvů ---
        int maxFontSize = r.height / 9;
        Font titleFont = new Font("Serif", Font.BOLD, maxFontSize);
        g.setFont(titleFont);
        FontMetrics fm = g.getFontMetrics();

        // Pokud je text moc široký, smyčka postupně zmenšuje font
        while (fm.stringWidth(item.name) > maxW && titleFont.getSize() > 12) {
            titleFont = new Font("Serif", Font.BOLD, titleFont.getSize() - 1);
            g.setFont(titleFont);
            fm = g.getFontMetrics();
        }

        g.setColor(new Color(250, 235, 200)); // Parchment white
        g.drawString(item.name, tx, y);
        y += r.height / 8;

        // Description - Změněno na Serif pro středověký vzhled
        g.setFont(new Font("Serif", Font.PLAIN, r.height / 15));
        g.setColor(new Color(210, 195, 160));
        drawWrapped(g, item.description, tx, y, maxW, g.getFontMetrics().getHeight() + 2);

        // Stat pill (passive tomes)
        if (item.stat != null) {
            int pillY = r.y + r.height - pad - r.height / 12;
            drawBadge(g, item.stat, tx, pillY + r.height / 14, new Color(80, 140, 70));
        }
    }

    /** Draws a pill badge and returns the y baseline used. */
    private int drawBadge(Graphics2D g, String text, int x, int y, Color color) {
        Font badgeFont = new Font("Arial", Font.BOLD, 13);
        FontMetrics fm = g.getFontMetrics(badgeFont);
        int bw = fm.stringWidth(text) + 18, bh = 22;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 55));
        g.fillRoundRect(x, y - bh + 5, bw, bh, 10, 10);
        g.setColor(color);
        g.setFont(badgeFont);
        g.drawString(text, x + 9, y);
        return y + bh / 2;
    }

    private void drawWrapped(Graphics2D g, String text, int x, int y, int maxW, int lineH) {
        if (text == null) return;
        FontMetrics fm = g.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int curY = y;
        for (String word : text.split(" ")) {
            String test = line.length() > 0 ? line + " " + word : word;
            if (fm.stringWidth(test) > maxW && line.length() > 0) {
                g.drawString(line.toString(), x, curY);
                curY += lineH;
                line = new StringBuilder(word);
            } else line = new StringBuilder(test);
        }
        if (line.length() > 0) g.drawString(line.toString(), x, curY);
    }

    private Rectangle[] cardRects(int W, int H) {
        int n      = choices != null ? choices.size() : 3;
        int cardW  = (int)(W * 0.27);
        int cardH  = (int)(H * 0.58);
        int gap    = (int)(W * 0.035);
        int totalW = n * cardW + (n - 1) * gap;
        int sx     = (W - totalW) / 2;
        int sy     = (H - cardH) / 2 + H / 16;
        Rectangle[] r = new Rectangle[n];
        for (int i = 0; i < n; i++)
            r[i] = new Rectangle(sx + i * (cardW + gap), sy, cardW, cardH);
        return r;
    }

    private Color categoryColor(String cat) {
        return "weapon".equals(cat) ? new Color(210, 100, 55) : new Color(115, 75, 200);
    }

    private Color typeColor(String t) {
        if (t == null) return Color.GRAY;
        return switch (t) {
            case "Melee"   -> new Color(215, 115, 45);
            case "Ranged"  -> new Color(55, 135, 215);
            case "Area"    -> new Color(200, 55, 55);
            case "Thrown"  -> new Color(55, 175, 175);
            case "Spell"   -> new Color(135, 75, 215);
            case "Summon"  -> new Color(55, 175, 75);
            case "Buff"    -> new Color(215, 175, 35);
            case "Passive" -> new Color(135, 95, 200);
            default        -> new Color(115, 115, 125);
        };
    }

    private void drawCentered(Graphics2D g, String text, int y, int W) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (W - fm.stringWidth(text)) / 2, y);
    }
}