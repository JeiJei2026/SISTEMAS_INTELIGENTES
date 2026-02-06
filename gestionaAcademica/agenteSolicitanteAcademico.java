import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.*;
import jade.lang.acl.ACLMessage;

/** * ======================================================================= 
 * * Creas la carpeta out 
 * * javac -d out -cp "..\\jade.jar" *.java 
 * * java -cp ".;..\\jade.jar;out" jade.Boot -agents "soli:agenteSolicitanteAcademico;hist:agenteHistorialAcademico;mat:agenteMatricula;ast:agenteAsistencia" 
 * * ======================================================================= */

public class agenteSolicitanteAcademico extends Agent {

    protected void setup() {
        addBehaviour(new CyclicBehaviour(this) {
            private boolean terminado = false;

            public void action() {
                if (terminado) {
                    block(); // ya terminó, espera que JADE lo libere
                    return;
                }

                String decision = solicitarServicio("evaluacion-matricula");
                if (!decision.equals("Servicio no disponible")) {
                    System.out.println("Resultado Final: " + decision);
                    terminado = true; // marca que ya no hace más consultas
                } else {
                    System.out.println("Esperando servicio evaluacion-matricula...");
                    block(500); // espera medio segundo antes de volver a ejecutar
                }
            }
        });
    }

    private String solicitarServicio(String tipo) {
        try {
            DFAgentDescription template = new DFAgentDescription();
            ServiceDescription sd = new ServiceDescription();
            sd.setType(tipo);
            template.addServices(sd);

            DFAgentDescription[] result = DFService.search(this, template);
            if (result.length == 0) return "Servicio no disponible";

            AID receptor = result[0].getName();

            ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
            msg.addReceiver(receptor);
            msg.setContent("EVALUAR");
            send(msg);

            ACLMessage reply = blockingReceive();
            return reply.getContent();

        } catch (FIPAException e) {
            e.printStackTrace();
        }
        return "";
    }
}
