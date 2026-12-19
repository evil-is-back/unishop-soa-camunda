
package tn.unishop.soa.delegate;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component("enregistrerCommandeDelegate")
public class EnregistrerCommandeDelegate implements JavaDelegate {

    private final RestClient restClient;

    public EnregistrerCommandeDelegate() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8081/UniShop")
                .build();
    }

    @Override
    public void execute(DelegateExecution execution) {

        Integer produitId =
                (Integer) execution.getVariable("produitId");

        Integer quantite =
                (Integer) execution.getVariable("quantite");

        String nom =
                (String) execution.getVariable("nom");

        String email =
                (String) execution.getVariable("email");

        if (produitId == null || quantite == null
                || nom == null || email == null) {
            throw new IllegalArgumentException(
                    "Les informations de la commande sont obligatoires."
            );
        }

        Map<String, Object> commande = new HashMap<>();
        commande.put("nom", nom);
        commande.put("email", email);
        commande.put("produitId", produitId);
        commande.put("quantite", quantite);

        restClient.post()
                .uri("/api/commandes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(commande)
                .retrieve()
                .toBodilessEntity();

        execution.setVariable("statutCommande", "ENREGISTREE");
    }
}
