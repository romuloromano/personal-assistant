package br.com.assistant.domain.infrastructure.desktop;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.Startup;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.ConfigProvider;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.util.concurrent.atomic.AtomicBoolean;

@Startup
@ApplicationScoped
public class TrayManager {

    private static final int CONTROL_PORT = 18080;
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);

    @PostConstruct
    void init() {
        if (!STARTED.compareAndSet(false, true)) {
            return;
        }

        // 1. Verifica se já existe uma instância rodando; se sim, manda abrir o navegador e encerra esta segunda
        if (notifyRunningInstance()) {
            System.exit(0);
            return;
        }

        System.setProperty("java.awt.headless", "false");
        int port = ConfigProvider.getConfig()
                .getOptionalValue("quarkus.http.port", Integer.class)
                .orElse(8080);
        String url = "http://localhost:" + port;

        // 2. Inicia o ouvinte para futuros cliques no .exe
        startSingleInstanceListener(url);

        // 3. Abre o navegador uma única vez
        openBrowser(url);

        // 4. Adiciona o ícone na bandeja do sistema
        registerSystemTray(url);
    }

    private void registerSystemTray(String url) {
        if (!SystemTray.isSupported()) {
            return;
        }

        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image image = createDefaultIcon();

            PopupMenu popup = new PopupMenu();

            MenuItem openItem = new MenuItem("Abrir Assistente Pessoal");
            openItem.addActionListener(e -> openBrowser(url));

            MenuItem exitItem = new MenuItem("Encerrar");
            exitItem.addActionListener(e -> {
                for (TrayIcon icon : tray.getTrayIcons()) {
                    tray.remove(icon);
                }
                Quarkus.asyncExit();
            });

            popup.add(openItem);
            popup.addSeparator();
            popup.add(exitItem);

            TrayIcon trayIcon = new TrayIcon(image, "Assistente Pessoal (Ativo)", popup);
            trayIcon.setImageAutoSize(true);
            trayIcon.addActionListener(e -> openBrowser(url));

            tray.add(trayIcon);
        } catch (Exception ignored) {
        }
    }

    private void startSingleInstanceListener(String url) {
        Thread.ofVirtual().start(() -> {
            try (ServerSocket serverSocket = new ServerSocket(CONTROL_PORT, 5, InetAddress.getLoopbackAddress())) {
                while (!serverSocket.isClosed()) {
                    try (Socket client = serverSocket.accept();
                         BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
                        String command = in.readLine();
                        if ("OPEN".equals(command)) {
                            openBrowser(url);
                        }
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception ignored) {
            }
        });
    }

    private boolean notifyRunningInstance() {
        try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), CONTROL_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println("OPEN");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            }
        } catch (Exception ignored) {
        }
    }

    private Image createDefaultIcon() {
        int size = 32;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(16, 185, 129));
        g.fillRoundRect(2, 2, size - 4, size - 4, 8, 8);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        int x = (size - fm.stringWidth("A")) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g.drawString("A", x, y);
        g.dispose();
        return img;
    }
}