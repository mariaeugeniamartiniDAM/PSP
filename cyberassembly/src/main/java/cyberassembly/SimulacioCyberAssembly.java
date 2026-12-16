package cyberassembly;

import java.util.ArrayList;
import java.util.List;

/**
 * Programa principal de la simulació de CyberAssembly.
 * Crea els recursos compartits, llança tots els fils i espera la seva
 * finalització amb join() abans d'aturar els fils de servei.
 *
 * @author María Eugenia Martini
 */
public class SimulacioCyberAssembly {

    static final int NUM_ESTACIONS = 3;
    static final int NUM_ROBOTS = 5;
    static final int COTXES_PER_ROBOT = 3;
    static final int NUM_AGVS = 2;
    static final int CAPACITAT_CINTA = 4;

    public static void main(String[] args) {
        int totalCotxes = NUM_ROBOTS * COTXES_PER_ROBOT;

        // Recursos compartits
        EstacionsSoldadura estacions = new EstacionsSoldadura(NUM_ESTACIONS);
        TaulerRegistre tauler = new TaulerRegistre();
        CintaTransportadora cinta = new CintaTransportadora(CAPACITAT_CINTA);
        SupervisorCentral supervisor = new SupervisorCentral();

        // Fils de feina (acaben sols quan han fet tota la seva feina)
        List<RobotTask> tasquesRobot = new ArrayList<>();
        List<Thread> robots = new ArrayList<>();
        for (int i = 1; i <= NUM_ROBOTS; i++) {
            RobotTask t = new RobotTask(i, COTXES_PER_ROBOT, cinta, estacions, tauler, supervisor);
            tasquesRobot.add(t);
            robots.add(new Thread(t, "Robot-" + i));
        }

        // Es reparteix el total de bateries entre els AGVs perquè cada bateria
        // produïda sigui consumida: així cap fil queda bloquejat per sempre.
        List<Thread> agvs = new ArrayList<>();
        int base = totalCotxes / NUM_AGVS;
        int resta = totalCotxes % NUM_AGVS;
        for (int i = 1; i <= NUM_AGVS; i++) {
            int aProduir = base + (i <= resta ? 1 : 0);
            agvs.add(new Thread(new AGVTask(i, aProduir, cinta, supervisor), "AGV-" + i));
        }

        // Fils de servei (s'aturen amb interrupt() quan la feina ha acabat)
        Thread filSupervisor = new Thread(supervisor, "Supervisor");
        Thread filDashboard = new Thread(
                new DashboardTask(estacions, cinta, tauler, supervisor, tasquesRobot), "Dashboard");
        Thread filSensor = new Thread(new SensorAvariesTask(estacions), "SensorAvaries");
        filSensor.setDaemon(true); // OPCIÓ B: fil dimoni
        Thread filTecnic = new Thread(new TecnicManteniment(estacions), "TecnicManteniment");

        System.out.println("=== Inici simulació CyberAssembly: " + NUM_ROBOTS + " robots, "
                + NUM_AGVS + " AGVs, " + NUM_ESTACIONS + " estacions, cinta de " + CAPACITAT_CINTA + " ===");

        List<Thread> serveis = List.of(filSupervisor, filDashboard, filSensor, filTecnic);
        serveis.forEach(Thread::start);
        agvs.forEach(Thread::start);
        robots.forEach(Thread::start);

        try {
            for (Thread t : robots) {
                t.join();
            }
            for (Thread t : agvs) {
                t.join();
            }
        } catch (InterruptedException e) {
            System.err.println("Simulació interrompuda: s'aturen els fils de feina.");
            Thread.currentThread().interrupt();
            robots.forEach(Thread::interrupt);
            agvs.forEach(Thread::interrupt);
        } finally {
            aturar(serveis);
        }

        // Informe final
        int cotxesFets = tasquesRobot.stream().mapToInt(RobotTask::getCotxesFinalitzats).sum();
        System.out.println("\nRESULTAT: COTXES=" + cotxesFets + "/" + totalCotxes
                + " | CERTIFICATS=" + tauler.getCertificats()
                + " | BATERIES_POSADES=" + cinta.getTotalPosades()
                + " | BATERIES_AGAFADES=" + cinta.getTotalAgafades());
    }

    /** Atura els fils de servei i n'espera la finalització amb join(). */
    private static void aturar(List<Thread> serveis) {
        serveis.forEach(Thread::interrupt);
        for (Thread t : serveis) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("=== Simulació finalitzada: tots els fils han acabat ===");
    }
}