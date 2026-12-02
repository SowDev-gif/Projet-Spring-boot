package sn.isep.tprest.service; // Package des services

import java.util.List; // Liste
import java.util.Map; // Map
import org.springframework.data.domain.Sort; // Tri
import org.springframework.stereotype.Service; // Déclare un service
import org.springframework.transaction.annotation.Transactional; // Transactions
import sn.isep.tprest.dto.ProductRequest; // Requête
import sn.isep.tprest.dto.ProductResponse; // Réponse
import sn.isep.tprest.entity.Product; // Entité
import sn.isep.tprest.exception.ResourceNotFoundException; // 404
import sn.isep.tprest.exception.ValidationFailedException; // 400
import sn.isep.tprest.repository.ProductRepository; // Repository

@Service // Bean Spring
public class ProductService { // Règles métier des produits
    private final ProductRepository productRepository; // Accès aux données

    public ProductService(ProductRepository productRepository) { // Injection
        this.productRepository = productRepository; // Mémorise le repository
    } // Fin du constructeur

    @Transactional // Transaction
    public ProductResponse create(ProductRequest request) { // Crée un produit
        checkPrice(request); // Contrôle défensif du prix
        Product product = new Product(); // Nouvelle entité
        apply(product, request); // Copie les champs
        return ProductResponse.from(productRepository.save(product)); // Enregistre et retourne le DTO
    } // Fin de create

    @Transactional(readOnly = true) // Lecture seule
    public List<ProductResponse> list() { // Liste des produits
        return productRepository.findAll(Sort.by("id")).stream().map(ProductResponse::from).toList(); // Liste vide -> tableau vide
    } // Fin de list

    @Transactional(readOnly = true) // Lecture seule
    public ProductResponse get(Long id) { // Consulte un produit
        return ProductResponse.from(find(id)); // 404 si absent
    } // Fin de get

    @Transactional // Transaction
    public ProductResponse update(Long id, ProductRequest request) { // Modifie un produit (PUT ne crée jamais)
        checkPrice(request); // Contrôle défensif du prix
        Product product = find(id); // 404 si absent
        apply(product, request); // Copie les champs
        return ProductResponse.from(productRepository.save(product)); // Enregistre
    } // Fin de update

    @Transactional // Transaction
    public void delete(Long id) { // Supprime un produit
        productRepository.delete(find(id)); // 404 si absent
    } // Fin de delete

    private Product find(Long id) { // Cherche ou lève 404
        return productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Produit introuvable")); // 404
    } // Fin de find

    private void apply(Product product, ProductRequest request) { // Copie DTO -> entité
        product.setName(request.name()); // Nom nettoyé
        product.setDescription(request.description()); // Description (null autorisée)
        product.setPrice(request.price()); // Prix exact
    } // Fin de apply

    private void checkPrice(ProductRequest request) { // Refuse plus de 2 décimales sans arrondir
        if (request.price() != null && request.price().scale() > 2) { // 1.230 a une échelle de 3
            throw new ValidationFailedException(Map.of("price", "Le prix doit avoir au plus 2 chiffres après la virgule")); // 400
        } // Fin du test
    } // Fin de checkPrice
} // Fin de la classe
