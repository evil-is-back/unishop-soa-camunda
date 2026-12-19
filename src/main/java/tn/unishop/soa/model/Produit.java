
package tn.unishop.soa.model;

public class Produit {

    private int id;
    private String nom;
    private String description;
    private double prix;
    private String categorie;
    private int stock;

    public Produit() {
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public double getPrix() {
        return prix;
    }

    public String getCategorie() {
        return categorie;
    }

    public int getStock() {
        return stock;
    }
}
