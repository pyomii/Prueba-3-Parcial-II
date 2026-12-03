package prueba_3_ii;

import java.awt.*;
import javax.swing.*;

public class DescargaMultiple extends JFrame {

    private final JProgressBar[] barras= new JProgressBar[3];
    private final JTextArea bitacora= new JTextArea();
    private final JButton btnIniciar= new JButton("Iniciar descargas");
    private final JButton btnCancelar= new JButton("Cancelar");

    private volatile boolean cancelado= false;
    private boolean descargasActivas= false;
    private int completadas= 0;
    private int terminadas= 0;

    public DescargaMultiple() {
        setTitle("Descarga Múltiple");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelBarras= new JPanel(new GridLayout(3, 1, 5, 5));
        panelBarras.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < 3; i++) {
            JPanel fila = new JPanel(new BorderLayout(5, 5));
            JLabel etiqueta= new JLabel("Archivo "+ (i + 1));
            barras[i] = new JProgressBar(0, 100);
            barras[i].setStringPainted(true);
            fila.add(etiqueta, BorderLayout.WEST);
            fila.add(barras[i], BorderLayout.CENTER);
            panelBarras.add(fila);
        }
        add(panelBarras, BorderLayout.NORTH);

        bitacora.setEditable(false);
        add(new JScrollPane(bitacora), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnIniciar);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);

        btnIniciar.addActionListener(e -> iniciarDescargas());
        btnCancelar.addActionListener(e -> cancelarDescargas());
    }

    private void iniciarDescargas() {
        if (descargasActivas) {
            agregarMensaje("ERROR: No puede iniciar otra descarga mientras hay descargas en curso.");
            return;
        }

        cancelado =false;
        descargasActivas= true;
        completadas= 0;
        terminadas= 0;

        for (int i = 0; i < 3; i++) {
            barras[i].setValue(0);
        }

        for (int i = 0; i < 3; i++) {
            Descarga descarga = new Descarga(i + 1, barras[i], this);
            new Thread(descarga).start();
        }

        agregarMensaje("Descargas iniciadas.");
    }

    private void cancelarDescargas() {
        if (!descargasActivas) {
            agregarMensaje("ERROR: No hay descargas por cancelar.");
            return;
        }

        cancelado= true;
        agregarMensaje("Cancelando descargas...");
    }

    boolean isCancelado() {
        return cancelado;
    }

    void agregarMensaje(String mensaje) {
        bitacora.append(mensaje + "\n");
        bitacora.setCaretPosition(bitacora.getDocument().getLength());
    }

    synchronized int registrarTerminada(boolean seCompleto) {
        terminadas++;
        if (seCompleto) {
            completadas++;
        }

        if (completadas == 3) {
            return 1;
        } else if (terminadas == 3) {
            return 2;
        }
        return 0;
    }

    void mostrarFin(int estado) {
        descargasActivas = false;
        if (estado== 1) {
            agregarMensaje("Todas las descargas han finalizado.");
        } else if (estado== 2) {
            agregarMensaje("Descargas canceladas.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DescargaMultiple ventana = new DescargaMultiple();
            ventana.setVisible(true);
        });
    }
}
