package fr.kamisoris.socitygamescore

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import org.json.JSONArray

class HistoriqueActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historique)

        afficherHistorique()
    }

    @SuppressLint("SetTextI18n")
    private fun afficherHistorique() {
        val conteneur = findViewById<LinearLayout>(R.id.listeHistorique) ?: return
        conteneur.removeAllViews()

        try {
            val prefs = getSharedPreferences("SocityGamePrefs", MODE_PRIVATE)
            val jsonTexte = prefs.getString("HISTORIQUE_PARTIES", "[]") ?: "[]"
            val parties = JSONArray(jsonTexte)

            if (parties.length() == 0) {
                val vide = TextView(this).apply {
                    text = "Aucune partie sauvegardée pour le moment."
                    textSize = 16f
                    setTextColor("#F5F0E6".toColorInt())
                    gravity = Gravity.CENTER
                    setPadding(16, 48, 16, 16)
                }
                conteneur.addView(vide)
                return
            }

            for (i in parties.length() - 1 downTo 0) {
                val partie = parties.optJSONObject(i) ?: continue
                val jeu = partie.optString("jeu", "Partie")
                val date = partie.optString("date", "")
                val resultats = partie.optJSONArray("resultats") ?: JSONArray()

                // Dessin direct de la carte royale sombre à bordure dorée (évite tout crash XML)
                val fondCarte = GradientDrawable().apply {
                    setColor("#B3141118".toColorInt())
                    cornerRadius = 26f
                    setStroke(3, "#D4AF37".toColorInt())
                }

                val carte = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = fondCarte
                    setPadding(32, 24, 32, 24)
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 24)
                    layoutParams = params
                }

                // En-tête : Jeu + Date à gauche / Bouton Supprimer à droite
                val ligneEntete = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }

                val entete = TextView(this).apply {
                    text = "$jeu  •  $date"
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor("#F3D57F".toColorInt())
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }

                val fondSupprimer = GradientDrawable().apply {
                    setColor("#991B1B".toColorInt())
                    cornerRadius = 18f
                    setStroke(2, "#F87171".toColorInt())
                }

                val btnSupprimer = Button(this).apply {
                    text = "Supprimer"
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    background = fondSupprimer
                    setPadding(24, 10, 24, 10)
                    setOnClickListener {
                        confirmerSuppression(i)
                    }
                }

                ligneEntete.addView(entete)
                ligneEntete.addView(btnSupprimer)
                carte.addView(ligneEntete)

                // Scores des joueurs (optString / optInt empêchent tout plantage si une clé diffère)
                for (j in 0 until resultats.length()) {
                    val joueur = resultats.optJSONObject(j) ?: continue
                    val nom = joueur.optString("nom", "Joueur ${j + 1}")
                    val score = if (joueur.has("scorea")) joueur.optInt("scorea", 0) else joueur.optInt("score", 0)

                    val ligneScore = TextView(this).apply {
                        text = "• $nom : $score pts"
                        textSize = 16f
                        setTextColor("#F5F0E6".toColorInt())
                        setPadding(0, 10, 0, 0)
                    }
                    carte.addView(ligneScore)
                }

                carte.setOnClickListener {
                    val activiteCible = if (jeu == "Flowers") FlowerActivity::class.java else FarawayActivity::class.java
                    val intent = Intent(this, activiteCible)
                    intent.putExtra("PARTIE_SAUVEGARDEE", partie.toString())
                    startActivity(intent)
                }

                conteneur.addView(carte)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Erreur historique : ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun confirmerSuppression(indexASupprimer: Int) {
        AlertDialog.Builder(this)
            .setTitle("Supprimer la partie")
            .setMessage("Voulez-vous vraiment supprimer cette fiche de score ?")
            .setPositiveButton("Supprimer") { _, _ ->
                val prefs = getSharedPreferences("SocityGamePrefs", MODE_PRIVATE)
                val parties = JSONArray(prefs.getString("HISTORIQUE_PARTIES", "[]"))
                val nouvelleListe = JSONArray()

                for (k in 0 until parties.length()) {
                    if (k != indexASupprimer) {
                        nouvelleListe.put(parties.getJSONObject(k))
                    }
                }

                prefs.edit { putString("HISTORIQUE_PARTIES", nouvelleListe.toString()) }
                Toast.makeText(this, "Partie supprimée", Toast.LENGTH_SHORT).show()
                afficherHistorique()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
