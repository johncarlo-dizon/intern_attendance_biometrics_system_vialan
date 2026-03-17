package swing;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;

public class ImageLogo extends JComponent {

    private Icon icon;
    private int borderSize;

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
        repaint();
    }

    public int getBorderSize() {
        return borderSize;
    }

    public void setBorderSize(int borderSize) {
        this.borderSize = borderSize;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (icon == null) return;

        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height);

        int x = (width - size) / 2;
        int y = (height - size) / 2;

        int border = borderSize * 2;
        int innerSize = size - border;

        Rectangle imgSize = getAutoSize(icon, innerSize);

        BufferedImage img = new BufferedImage(
                innerSize, innerSize, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D gImg = img.createGraphics();
        gImg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Square mask
        gImg.fillRect(0, 0, innerSize, innerSize);

        Composite old = gImg.getComposite();
        gImg.setComposite(AlphaComposite.SrcIn);
        gImg.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        gImg.drawImage(
                toImage(icon),
                imgSize.x,
                imgSize.y,
                imgSize.width,
                imgSize.height,
                null
        );

        gImg.setComposite(old);
        gImg.dispose();

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Border
        if (borderSize > 0) {
            g2.setColor(getForeground());
            g2.fillRect(x, y, size, size);
        }

        // Background
        if (isOpaque()) {
            g2.setColor(getBackground());
            g2.fillRect(
                    x + borderSize,
                    y + borderSize,
                    innerSize,
                    innerSize
            );
        }

        // Image
        g2.drawImage(
                img,
                x + borderSize,
                y + borderSize,
                null
        );
    }

    private Rectangle getAutoSize(Icon image, int size) {
        int iw = image.getIconWidth();
        int ih = image.getIconHeight();

        double scale = Math.max(
                (double) size / iw,
                (double) size / ih
        );

        int w = Math.max(1, (int) (iw * scale));
        int h = Math.max(1, (int) (ih * scale));

        int x = (size - w) / 2;
        int y = (size - h) / 2;

        return new Rectangle(new Point(x, y), new Dimension(w, h));
    }

    private Image toImage(Icon icon) {
        return ((ImageIcon) icon).getImage();
    }
}
