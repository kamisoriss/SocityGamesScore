package fr.kamisoris.socitygamescore

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import androidx.core.graphics.toColorInt
import androidx.core.content.edit

class HistoriqueActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historique)

        afficherHistorique()
    }

    @SuppressLint("SetTextI18n")
    private fun afficherHistorique() {
        val conteneur = findViewById<LinearLayout>(R.id.listeHistorique)
        conteneur.removeAllViews() // Vide la liste avant de la redessiner

        val prefs = getSharedPreferences("SocityGamePrefs", MODE_PRIVATE)
        val jsonTexte = prefs.getString("HISTORIQUE_PARTIES", "[]")
        val parties = JSONArray(jsonTexte)

        if (parties.length() == 0) {
            val vide = TextView(this).apply {
                text = "Aucune partie sauvegardée pour le moment."
                textSize = 16f
                setPadding(16, 32, 16, 16)
            }
            conteneur.addView(vide)
            return
        }

        // Affiche les parties de la plus récente à la plus ancienne
        for (i in parties.length() - 1 downTo 0) {
            val partie = parties.getJSONObject(i)
            val jeu = partie.getString("jeu")
            val date = partie.getString("date")
            val resultats = partie.getJSONArray("resultats")

            val carte = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor("#F1F5F9".toColorInt())
                setPadding(32, 24, 32, 24)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, 24)
                layoutParams = params
            }

            // Ligne du haut de la carte : Titre/Date à gauche + Bouton Supprimer à droite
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
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
                setTextColor("#131A38".toColorInt())
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val btnSupprimer = Button(this).apply {
                text = "Supprimer"
                textSize = 12f
                setTextColor(Color.WHITE)
                setBackgroundColor("#DC2626".toColorInt()) // Rouge
                setPadding(20, 8, 20, 8)
                setOnClickListener {
                    confirmerSuppression(i)
                }
            }

            ligneEntete.addView(entete)
            ligneEntete.addView(btnSupprimer)
            carte.addView(ligneEntete)

            // Affichage des scores des joueurs
            for (j in 0 until resultats.length()) {
                val joueur = resultats.getJSONObject(j)
                val nom = joueur.getString("nom")
                val score = joueur.getInt("score")

                val ligneScore = TextView(this).apply {
                    text = "• $nom : $score pts"
                    textSize = 16f
                    setTextColor("#334155".toColorInt())
                    setPadding(0, 8, 0, 0)
                }
                carte.addView(ligneScore)
            }

            // Clic sur la carte pour rouvrir la fiche complète
            carte.setOnClickListener {
                val intent = Intent(this, FarawayActivity::class.java)
                intent.putExtra("PARTIE_SAUVEGARDEE", partie.toString())
                startActivity(intent)
            }

            conteneur.addView(carte)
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

                // Recopie toutes les parties sauf celle à l'index supprimé
                for (k in 0 until parties.length()) {
                    if (k != indexASupprimer) {
                        nouvelleListe.put(parties.getJSONObject(k))
                    }
                }

                prefs.edit { putString("HISTORIQUE_PARTIES", nouvelleListe.toString()) }
                Toast.makeText(this, "Partie supprimée", Toast.LENGTH_SHORT).show()
                afficherHistorique() // Rafraîchit l'écran immédiatement
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
