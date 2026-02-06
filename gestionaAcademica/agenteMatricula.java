import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.*;
import jade.lang.acl.ACLMessage;

public class agenteMatricula extends Agent {

    protected void setup() {
        registrarServicio("evaluacion-matricula");

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {

                    String historial = solicitarServicio("historial-academico");
                    String asistencia = solicitarServicio("control-asistencia");

                    boolean promedioOk = historial.contains("APROBADO");
                    boolean asistenciaOk = asistencia.contains("VALIDO");

                    String decision = (promedioOk && asistenciaOk)
                            ? "MATRICULA APROBADA"
                            : "MATRICULA OBSERVADA";

                    ACLMessage reply = msg.createReply();
                    reply.setContent(decision);
                    send(reply);
                } else {
                    block();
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
            if (result.length == 0) return "";

            ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
            msg.addReceiver(result[0].getName());
            msg.setContent("CONSULTA");
            send(msg);

            ACLMessage reply = blockingReceive();
            return reply.getContent();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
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