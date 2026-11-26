import java.applet.Applet;
import java.awt.Font;
import java.awt.Graphics;

/** Run with JDK 8:  appletviewer bankapplet.html */
public class BankApplet extends Applet {
    private String holder;
    private String bank;

    @Override
    public void init() {
        holder = getParameter("holderName");
        bank = getParameter("bankName");
        if (holder == null) holder = "Unknown holder";
        if (bank == null) bank = "Unknown bank";
        System.out.println("init(): parameters read");
    }

    @Override
    public void start() {
        System.out.println("start(): applet visible/running");
    }

    @Override
    public void paint(Graphics g) {
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Bank: " + bank, 20, 40);
        g.drawString("Account holder: " + holder, 20, 70);
    }

    @Override
    public void stop() {
        System.out.println("stop(): applet hidden/paused");
    }

    @Override
    public void destroy() {
        System.out.println("destroy(): releasing resources");
    }
}
