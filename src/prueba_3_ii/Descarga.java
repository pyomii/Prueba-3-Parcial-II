package prueba_3_ii;

import javax.swing.*;

public class Descarga implements Runnable {

    private final int numero;
    private final JProgressBar barra;
    private final DescargaMultiple ventana;
    private final int velocidad;

    public Descarga(int numero, JProgressBar barra, DescargaMultiple ventana) {
        this.numero=numero;
        this.barra=barra;
        this.ventana=ventana;
        this.velocidad=100 +(int)(Math.random()*250);
    }

    @Override
    public void run() {
        int progreso=0;
        boolean seCompleto=false;

        while (progreso<100 && !ventana.isCancelado()) {
            try {
                Thread.sleep(velocidad);
            } catch (InterruptedException e) {
                break;
            }

            if (ventana.isCancelado()) {
                break;
            }

            progreso+= 1 +(int)(Math.random()*6);
            if (progreso>100) {
                progreso=100;
            }

            final int valor= progreso;
            SwingUtilities.invokeLater(() -> {
                barra.setValue(valor);
                ventana.agregarMensaje("Archivo " + numero + ": descarga al " + valor + "%");
            });

            if (progreso== 100) {
                seCompleto=true;
            }
        }

        if (seCompleto) {
            SwingUtilities.invokeLater(() -> 
                    ventana.agregarMensaje("Archivo " + numero + ": descarga completada"));
        }

        int estado=ventana.registrarTerminada(seCompleto);
        if (estado!=0) {
            SwingUtilities.invokeLater(() -> ventana.mostrarFin(estado));
        }
    }
}
