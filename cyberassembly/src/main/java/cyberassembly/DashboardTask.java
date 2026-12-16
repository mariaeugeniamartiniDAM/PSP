package cyberassembly;

import java.util.List;

/**
 * Mostra per consola, periòdicament, l'estat de tots els recursos.
 *
 * @author María Eugenia Martini
 */
public class DashboardTask implements Runnable {

    private static final long PERIODE_MS = 1000;

    private final EstacionsSoldadura estacions;
    private final CintaTransportadora cinta;
    private final TaulerRegistre tauler;
    private final SupervisorCentral supervisor;
    private final List<RobotTask> robots;
    private final long inici = System.currentTimeMillis();

    public DashboardTask(EstacionsSoldadura estacions, CintaTransportadora cinta,
                         TaulerRegistre tauler, SupervisorCentral supervisor,
                         List<RobotTask> robots) {
        this.estacions = estacions;
        this.cinta = cinta;
        this.tauler = tauler;
        this.supervisor = supervisor;
        this.robots = robots;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                imprimir();
                Thread.sleep(PERIODE_MS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void imprimir() {
        long segons = (System.currentTimeMillis() - inici) / 1000;
        StringBuilder sb = new StringBuilder();
        sb.append("\n======== DASHBOARD (t=").append(segons).append("s) ========\n");
        sb.append(" Estacions : ").append(estacions.descripcio())
          .append("  -> ").append(estacions.ocupades()).append("/").append(estacions.total())
          .append(" ocupades, ").append(estacions.avariades()).append(" avariades\n");
        sb.append(" Cinta     : ").append(cinta.mida()).append("/").append(cinta.getCapacitat())
          .append(" bateries (posades ").append(cinta.getTotalPosades())
          .append(", agafades ").append(cinta.getTotalAgafades()).append(")\n");
        sb.append(" Tauler    : ").append(tauler.getCertificats()).append(" certificats signats\n");
        sb.append(" Alerta    : ").append(supervisor.isAlertaActiva() ? "SUPERESCALFAMENT" : "cap").append("\n");
        sb.append(" Robots    : ");
        for (RobotTask r : robots) {
            sb.append("R").append(r.getId()).append("=").append(r.getEstat())
              .append("(").append(r.getCotxesFinalitzats()).append("/").append(r.getCotxesObjectiu()).append(") ");
        }
        sb.append("\n==========================================");
        System.out.println(sb); // una sola crida: les línies del dashboard no s'entrellacen amb altres fils
    }
}