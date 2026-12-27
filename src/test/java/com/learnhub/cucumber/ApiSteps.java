package com.learnhub.cucumber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.learnhub.model.Apprenant;
import com.learnhub.model.Categorie;
import com.learnhub.model.Cours;
import com.learnhub.model.Inscription;
import com.learnhub.repository.ApprenantRepository;
import com.learnhub.repository.CategorieRepository;
import com.learnhub.repository.CoursRepository;
import com.learnhub.repository.InscriptionRepository;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Soit;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

public class ApiSteps {

    @Autowired
    private ApprenantRepository apprenantRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private CoursRepository coursRepository;

    @Autowired
    private InscriptionRepository inscriptionRepository;

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();
    private HttpResponse<String> reponse;

    // ---------- Outils HTTP (client du JDK) ----------

    private void envoyer(String methode, String chemin, String json) throws Exception {
        HttpRequest.Builder requete = HttpRequest
                .newBuilder(URI.create("http://localhost:" + port + chemin))
                .header("Content-Type", "application/json");
        HttpRequest.BodyPublisher corps = json == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json);
        reponse = client.send(requete.method(methode, corps).build(), HttpResponse.BodyHandlers.ofString());
    }

    private Categorie categorie(String nom) {
        return categorieRepository.findAll().stream()
                .filter(c -> c.getNom().equals(nom)).findFirst().orElseThrow();
    }

    private Cours cours(String titre) {
        return coursRepository.findAll().stream()
                .filter(c -> c.getTitre().equals(titre)).findFirst().orElseThrow();
    }

    private Apprenant apprenant(String nom) {
        return apprenantRepository.findAll().stream()
                .filter(a -> a.getNom().equals(nom)).findFirst().orElseThrow();
    }

    private Inscription inscription(String nom, String titre) {
        return inscriptionRepository.findAll().stream()
                .filter(i -> i.getApprenant().getNom().equals(nom) && i.getCours().getTitre().equals(titre))
                .findFirst().orElseThrow();
    }

    // ---------- État initial ----------

    @Soit("aucune donnée n'est enregistrée")
    public void aucuneDonneeNEstEnregistree() {
        inscriptionRepository.deleteAll();
        coursRepository.deleteAll();
        categorieRepository.deleteAll();
        apprenantRepository.deleteAll();
    }

    @Soit("l'apprenant {string} avec l'email {string} existe")
    public void lApprenantExiste(String nom, String email) {
        apprenantRepository.save(new Apprenant(nom, email));
    }

    @Soit("la catégorie {string} existe")
    public void laCategorieExiste(String nom) {
        categorieRepository.save(new Categorie(nom));
    }

    @Soit("le cours {string} de la catégorie {string} existe")
    public void leCoursExiste(String titre, String nomCategorie) {
        coursRepository.save(new Cours(titre, "", categorie(nomCategorie)));
    }

    @Soit("l'apprenant {string} est inscrit au cours {string}")
    public void lApprenantEstInscrit(String nom, String titre) {
        inscriptionRepository.save(new Inscription(apprenant(nom), cours(titre)));
    }

    // ---------- Actions : apprenants ----------

    @Quand("j'ajoute l'apprenant {string} avec l'email {string}")
    public void jAjouteLApprenant(String nom, String email) throws Exception {
        envoyer("POST", "/api/apprenants", "{\"nom\":\"" + nom + "\",\"email\":\"" + email + "\"}");
    }

    @Quand("je supprime l'apprenant d'email {string}")
    public void jeSupprimeLApprenant(String email) throws Exception {
        Long id = apprenantRepository.findAll().stream()
                .filter(a -> a.getEmail().equals(email)).findFirst().orElseThrow().getId();
        envoyer("DELETE", "/api/apprenants/" + id, null);
    }

    // ---------- Actions : cours ----------

    @Quand("je crée le cours {string} dans la catégorie {string}")
    public void jeCreeLeCours(String titre, String nomCategorie) throws Exception {
        Long id = categorie(nomCategorie).getId();
        envoyer("POST", "/api/cours", "{\"titre\":\"" + titre + "\",\"categorieId\":" + id + "}");
    }

    @Quand("je crée le cours {string} dans une catégorie inexistante")
    public void jeCreeLeCoursSansCategorie(String titre) throws Exception {
        envoyer("POST", "/api/cours", "{\"titre\":\"" + titre + "\",\"categorieId\":999999}");
    }

    @Quand("je recherche les cours dont le titre contient {string}")
    public void jeRechercheLesCours(String texte) throws Exception {
        envoyer("GET", "/api/cours?titre=" + URLEncoder.encode(texte, StandardCharsets.UTF_8), null);
    }

    // ---------- Actions : inscriptions ----------

    @Quand("j'inscris l'apprenant {string} au cours {string}")
    public void jInscrisLApprenant(String nom, String titre) throws Exception {
        envoyer("POST", "/api/inscriptions", "{\"apprenantId\":" + apprenant(nom).getId()
                + ",\"coursId\":" + cours(titre).getId() + "}");
    }

    @Quand("je mets la progression de {string} sur le cours {string} à {int}")
    public void jeMetsLaProgression(String nom, String titre, int progression) throws Exception {
        Long id = inscription(nom, titre).getId();
        envoyer("PUT", "/api/inscriptions/" + id + "/progression", "{\"progression\":" + progression + "}");
    }

    // ---------- Vérifications ----------

    @Alors("la réponse a le code {int}")
    public void laReponseALeCode(int code) {
        assertEquals(code, reponse.statusCode(), "Réponse reçue : " + reponse.body());
    }

    @Alors("le message d'erreur est {string}")
    public void leMessageDErreurEst(String message) {
        assertTrue(reponse.body().contains(message), "Réponse reçue : " + reponse.body());
    }

    @Alors("la liste contient {int} apprenant(s)")
    public void laListeContient(int attendu) {
        assertEquals(attendu, apprenantRepository.count());
    }

    @Alors("l'ajout est refusé")
    public void lAjoutEstRefuse() {
        assertEquals(400, reponse.statusCode(), "Réponse reçue : " + reponse.body());
    }

    @Alors("la réponse contient {int} cours")
    public void laReponseContientCours(int attendu) {
        int trouves = reponse.body().split("\"titre\"", -1).length - 1;
        assertEquals(attendu, trouves, "Réponse reçue : " + reponse.body());
    }

    @Alors("le cours est marqué comme terminé")
    public void leCoursEstTermine() {
        assertEquals(200, reponse.statusCode(), "Réponse reçue : " + reponse.body());
        assertTrue(reponse.body().contains("\"termine\":true"), "Réponse reçue : " + reponse.body());
    }
}
