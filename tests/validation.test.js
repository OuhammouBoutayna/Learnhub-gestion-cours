const test = require("node:test");
const assert = require("node:assert/strict");
const { validerNom, validerEmail, verifierApprenant } = require("../src/main/resources/static/validation.js");

test("accepte un nom valide", () => {
    assert.equal(validerNom("Sara"), true);
});

test("refuse un nom vide ou composé d'espaces", () => {
    assert.equal(validerNom(""), false);
    assert.equal(validerNom("   "), false);
});

test("refuse une valeur qui n'est pas une chaîne", () => {
    assert.equal(validerNom(null), false);
});

test("accepte un email valide", () => {
    assert.equal(validerEmail("sara@univ.ma"), true);
});

test("refuse un email invalide", () => {
    assert.equal(validerEmail("pas-un-email"), false);
    assert.equal(validerEmail("karim@"), false);
});

test("retourne le message attendu", () => {
    assert.equal(verifierApprenant("", "a@b.ma"), "Le nom est obligatoire");
    assert.equal(verifierApprenant("Sara", "karim@"), "L'email n'est pas valide");
    assert.equal(verifierApprenant("Sara", "sara@univ.ma"), null);
});
