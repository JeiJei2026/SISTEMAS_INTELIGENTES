import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.*;
import jade.lang.acl.ACLMessage;

public class agenteAsistencia extends Agent {

    protected void setup() {
        registrarServicio("control-asistencia");

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    int asistencia = 80;
                    String estado = asistencia >= 70 ? "VALIDO" : "INVALIDO";

                    ACLMessage reply = msg.createReply();
                    reply.setContent("ASISTENCIA=" + asistencia + ";ESTADO=" + estado);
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
