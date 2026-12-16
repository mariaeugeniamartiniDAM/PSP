
package cyberassembly;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Robot d'ensamblatge. Per cada cotxe:
 *   1. agafa una bateria de la cinta — (ReentrantLock + Condition)
 *   2. ocupa una estació de soldadura — (Semaphore comptador)
 *   3. signa el certificat al tauler — (Semaphore binari)
 * Abans de cada fase comprova si hi ha alerta d'emergència (wait/notifyAll).
 *
 * @author María Eugenia Martini
 */
public class RobotTask implements Runnable {

    private final int id;
    private final int cotxesObjectiu;
    private final CintaTransportadora cinta;
    private final EstacionsSoldadura estacions;
    private final TaulerRegistre tauler;
    private final SupervisorCentral supervisor;

    // volatile: el dashboard els llegeix des d'un altre fil
    private volatile EstatRobot estat = EstatRobot.ESPERANT_BATERIA;
    private volatile int cotxesFinalitzats = 0;

    public RobotTask(int id, int cotxesObjectiu, CintaTransportadora cinta,
                     EstacionsSoldadura estacions, TaulerRegistre tauler,
                     SupervisorCentral supervisor) {
        this.id = id;
        this.cotxesObjectiu = cotxesObjectiu;
        this.cinta = cinta;
        this.estacions = estacions;
        this.tauler = tauler;
        this.supervisor = supervisor;
    }

    @Override
    public void run() {
        try {
            for (int cotxe = 1; cotxe <= cotxesObjectiu; cotxe++) {
                comprovarAlerta();
                estat = EstatRobot.ESPERANT_BATERIA;
                Bateria bateria = cinta.agafar();
                System.out.println("[R" + id + "] agafa " + bateria.codi() + " (cotxe #" + cotxe + ")");

                comprovarAlerta();
                estat = EstatRobot.ESPERANT_ESTACIO;
                int estacio = estacions.ocupar(id);
                try {
                    estat = EstatRobot.SOLDANT;
                    System.out.println("[R" + id + "] solda a l'estació E" + (estacio + 1));
                    Thread.sleep(ThreadLocalRandom.current().nextInt(800, 1500));
                } finally {
                    estacions.alliberar(estacio); // sempre allibera, encara que l'interrompin
                }

                comprovarAlerta();
                estat = EstatRobot.SIGNANT_CERTIFICAT;
                tauler.signarCertificat(id, cotxe);

                cotxesFinalitzats = cotxe;
                System.out.println("[R" + id + "] ha finalitzat el cotxe #" + cotxe);
            }
            estat = EstatRobot.ACABAT;
        } catch (InterruptedException e) {
            estat = EstatRobot.INTERROMPUT;
            Thread.currentThread().interrupt();
            System.out.println("[R" + id + "] interromput");
        }
    }

    /** Punt de control de seguretat: si hi ha alerta, el robot es pausa. */
    private void comprovarAlerta() throws InterruptedException {
        if (supervisor.isAlertaActiva()) {
            EstatRobot anterior = estat;
            estat = EstatRobot.PAUSAT_ALERTA;
            supervisor.esperarFinsResolucio();
            estat = anterior;
        }
    }

    public int getId() {
        return id;
    }

    public EstatRobot getEstat() {
        return estat;
    }

    public int getCotxesFinalitzats() {
        return cotxesFinalitzats;
    }

    public int getCotxesObjectiu() {
        return cotxesObjectiu;
    }
}