package com.boutique.maison.model;

public enum OrderStatus {
    PENDING("Commande confirmée", "Votre commande a été confirmée"),
    PAID("Paiement reçu", "Nous avons reçu votre paiement"),
    SHIPPED("Expédition en cours", "Votre colis est en route"),
    IN_DELIVERY("En cours de livraison", "Votre colis arrive aujourd'hui"),
    DELIVERED("Livré", "Votre commande a été livrée"),
    CANCELLED("Annulée", "Votre commande a été annulée");

    private final String label;
    private final String description;

    OrderStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
}
