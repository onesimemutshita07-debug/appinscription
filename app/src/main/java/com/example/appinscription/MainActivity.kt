package com.example.appinscription

enum class Promotion(val libelle: String, val cycle: String) {
    L1_LMD_INFO("L1 LMD INFO", "Licence"),
    L2_LMD_INFO("L2 LMD INFO", "Licence"),
    L3_LMD_INFO("L3 LMD INFO", "Licence"),
    M1_LMD_INFO("M1 LMD INFO", "Master"),
    M2_LMD_INFO("M2 LMD INFO", "Master");

    companion object {
        fun depuisNumero(choix: Int): Promotion? = entries.getOrNull(choix - 1)
    }
}

data class Etudiant(
    val matricule: String,
    val nomComplet: String,
    val email: String,
    val promotion: Promotion
)

class ServiceInscription {
    private val faculte = "Faculté des Sciences et Technologies"
    private val departement = "Département d'Informatique"
    private val inscrits = mutableListOf<Etudiant>()

    fun inscrire(matricule: String, nomComplet: String, email: String, promotion: Promotion): Result<Etudiant> {
        val matClean = matricule.trim().uppercase()
        val nomClean = nomComplet.trim()
        val emailClean = email.trim()

        if (matClean.isEmpty()) return Result.failure(IllegalArgumentException("Le matricule est obligatoire."))
        if (nomClean.length < 2) return Result.failure(IllegalArgumentException("Le nom complet est trop court."))
        if (!emailClean.contains("@") || !emailClean.contains(".")) {
            return Result.failure(IllegalArgumentException("Adresse e-mail invalide."))
        }
        if (inscrits.any { it.matricule.equals(matClean, ignoreCase = true) }) {
            return Result.failure(IllegalStateException("Un étudiant avec le matricule $matClean est déjà inscrit."))
        }

        val etudiant = Etudiant(matClean, nomClean, emailClean, promotion)
        inscrits.add(etudiant)
        return Result.success(etudiant)
    }

    fun afficherTous() {
        println("\n=== $faculte — $departement ===")
        if (inscrits.isEmpty()) {
            println("Aucun étudiant inscrit pour le moment.")
            return
        }
        inscrits.forEachIndexed { index, e ->
            println("${index + 1}. [${e.promotion.libelle}] ${e.matricule} — ${e.nomComplet} (${e.email})")
        }
    }

    fun afficherParPromotion(promotion: Promotion) {
        val liste = inscrits.filter { it.promotion == promotion }
        println("\n--- Promotion : ${promotion.libelle} (${promotion.cycle}) | Effectif : ${liste.size} ---")
        if (liste.isEmpty()) {
            println("Aucun étudiant inscrit dans cette promotion.")
            return
        }
        liste.forEach { e ->
            println("• ${e.matricule} — ${e.nomComplet} (${e.email})")
        }
    }

    fun rechercher(requete: String): List<Etudiant> {
        val q = requete.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return inscrits.filter {
            it.matricule.lowercase().contains(q) || it.nomComplet.lowercase().contains(q)
        }
    }

    fun afficherStatistiques() {
        println("\n=== Effectifs par promotion — $departement ===")
        Promotion.entries.forEach { promo ->
            val count = inscrits.count { it.promotion == promo }
            println("${promo.libelle.padEnd(14)} (${promo.cycle.padEnd(7)}) : $count étudiant(s)")
        }
        println("--------------------------------------------------")
        println("Total général : ${inscrits.size} étudiant(s) inscrit(s)")
    }
}

fun choisirPromotion(): Promotion? {
    println("\nChoisissez la promotion :")
    Promotion.entries.forEachIndexed { index, promo ->
        println("  ${index + 1}. ${promo.libelle} (${promo.cycle})")
    }
    print("Numéro de promotion : ")
    val num = readlnOrNull()?.trim()?.toIntOrNull() ?: return null
    return Promotion.depuisNumero(num)
}

fun main() {
    val service = ServiceInscription()

    // Exemples initiaux pour tester rapidement
    service.inscrire("INF-2026-001", "Amina Kabeya", "amina.kabeya@univ.edu", Promotion.L1_LMD_INFO)
    service.inscrire("INF-2026-002", "Patrick Tshibangu", "patrick.tshibangu@univ.edu", Promotion.L3_LMD_INFO)
    service.inscrire("INF-2026-003", "Nadia Ilunga", "nadia.ilunga@univ.edu", Promotion.M1_LMD_INFO)

    println("Système d'inscription — Sciences et Technologies / Informatique (LMD)")

    while (true) {
        println(
            """
            |
            |1. Inscrire un étudiant
            |2. Lister tous les inscrits
            |3. Lister par promotion (L1 à M2 LMD INFO)
            |4. Rechercher un étudiant (matricule ou nom)
            |5. Voir les statistiques par promotion
            |6. Quitter
            """.trimMargin()
        )
        print("Votre choix : ")

        when (readlnOrNull()?.trim()) {
            "1" -> {
                val promo = choisirPromotion()
                if (promo == null) {
                    println("Promotion invalide.")
                    continue
                }
                print("Matricule : ")
                val matricule = readlnOrNull().orEmpty()

                print("Nom complet : ")
                val nom = readlnOrNull().orEmpty()

                print("Email : ")
                val email = readlnOrNull().orEmpty()

                service.inscrire(matricule, nom, email, promo)
                    .onSuccess { e ->
                        println("Inscription validée : ${e.nomComplet} (${e.matricule}) en ${e.promotion.libelle}.")
                    }
                    .onFailure { err ->
                        println("Erreur : ${err.message}")
                    }
            }

            "2" -> service.afficherTous()

            "3" -> {
                val promo = choisirPromotion()
                if (promo == null) {
                    println("Promotion invalide.")
                } else {
                    service.afficherParPromotion(promo)
                }
            }

            "4" -> {
                print("Entrez un matricule ou un nom : ")
                val q = readlnOrNull().orEmpty()
                val resultats = service.rechercher(q)
                if (resultats.isEmpty()) {
                    println("Aucun résultat trouvé.")
                } else {
                    println("\nRésultats (${resultats.size}) :")
                    resultats.forEach { e ->
                        println("• [${e.promotion.libelle}] ${e.matricule} — ${e.nomComplet} (${e.email})")
                    }
                }
            }

            "5" -> service.afficherStatistiques()

            "6" -> {
                println("Fermeture du système d'inscription.")
                break
            }

            else -> println("Choix invalide, entrez un chiffre entre 1 et 6.")
        }
    }
}