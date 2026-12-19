
package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import tn.unishop.soa.model.Produit;

@Component("recupererProduitDelegate")
public class RecupererProduitDelegate implements JavaDelegate {

    private final RestClient restClient;

    public RecupererProduitDelegate() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8081/UniShop")
                .build();
    }

    @Override
    public void execute(DelegateExecution execution) {

        Integer produitId = (Integer) execution.getVariable("produitId");
        Integer quantite = (Integer) execution.getVariable("quantite");

        if (produitId == null || quantite == null || quantite <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant du produit et une quantité positive sont obligatoires.");
        }

        try {
            Produit produit = restClient.get()
                    .uri("/api/produit?id={id}", produitId)
                    .retrieve()
                    .body(Produit.class);

            if (produit == null) {
                execution.setVariable("produitDisponible", false);
                return;
            }

            execution.setVariable("produitNom", produit.getNom());
            execution.setVariable("produitPrix", produit.getPrix());
            execution.setVariable("produitStock", produit.getStock());

            // Le stock doit être suffisant pour la quantité demandée.
            execution.setVariable(
                    "produitDisponible",
                    produit.getStock() >= quantite
            );

        } catch (HttpClientErrorException.NotFound e) {

            // Produit inexistant : le processus suivra la branche de refus.
            execution.setVariable("produitDisponible", false);
            execution.setVariable("produitNom", "Produit introuvable");
        }
    }
}
