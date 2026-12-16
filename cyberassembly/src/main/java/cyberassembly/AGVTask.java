package cyberassembly;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Plataforma AGV (productor): carrega paquets de bateries a la cinta.
 * També respecta l'alerta del Supervisor Central.
 *
 * @author María Eugenia Martini
 */
public class AGVTask implements Runnable {

    private final int id;
    private final int bateriesAProduir;
    private final CintaTransportadora cinta;
    private final SupervisorCentral supervisor;

    public AGVTask(int id, int bateriesAProduir, CintaTransportadora cinta, SupervisorCentral supervisor) {
        this.id = id;
        this.bateriesAProduir = bateriesAProduir;
        this.cinta = cinta;
        this.supervisor = supervisor;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= bateriesAProduir; i++) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(300, 800)); // temps de preparar el paquet
                supervisor.esperarFinsResolucio();
                Bateria b = new Bateria("AGV" + id + "-B" + i);
                cinta.posar(b);
                System.out.println("[AGV" + id + "] carrega " + b.codi() + " a la cinta");
            }
            System.out.println("[AGV" + id + "] ha acabat el seu torn");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[AGV" + id + "] interromput");
        }
    }
}
