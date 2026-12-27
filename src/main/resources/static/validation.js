// Règles de validation côté navigateur (mêmes messages que l'API).
// Testées avec Node.js : voir tests/validation.test.js (Atelier 3).

function validerNom(nom) {
    return typeof nom === "string" && nom.trim().length > 0;
}

function validerEmail(email) {
    return typeof email === "string" && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
}

// Retourne le message d'erreur à afficher, ou null si les données sont valides
function verifierApprenant(nom, email) {
    if (!validerNom(nom)) {
        return "Le nom est obligatoire";
    }
    if (!validerEmail(email)) {
        return "L'email n'est pas valide";
    }
    return null;
}

// Permet d'utiliser les fonctions dans Node.js pour les tests
if (typeof module !== "undefined" && module.exports) {
    module.exports = { validerNom, validerEmail, verifierApprenant };
}
