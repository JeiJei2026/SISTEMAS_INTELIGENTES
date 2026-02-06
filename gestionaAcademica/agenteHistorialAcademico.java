import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.*;
import jade.lang.acl.ACLMessage;

public class agenteHistorialAcademico extends Agent {

    protected void setup() {
        registrarServicio("historial-academico");
        addBehaviour(new CyclicBehaviour() {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    int promedio = 14;
                    String estado = promedio >= 11 ? "APROBADO" : "DESAPROBADO";

                    ACLMessage reply = msg.createReply();
                    reply.setContent("PROMEDIO=" + promedio + ";ESTADO=" + estado);
                    send(reply);
                } else {
                    block();
                }
            }
        });
    }

    private void registrarServicio(String tipo) {
        ServiceDescription sd = new ServiceDescription();
        sd.setType(tipo);
        sd.setName(getLocalName());

        DFAgentDescription dfd = new DFAgentDescription();
        dfd.addServices(sd);

        try {
            DFService.register(this, dfd);
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }
}

