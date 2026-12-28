package fr.kamisoris.socitygamescore

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.widget.TextViewCompat
import androidx.core.content.edit

class FarawayActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faraway)

        val grille = findViewById<LinearLayout>(R.id.grillescore)
        val partieJsonStr = intent.getStringExtra("PARTIE_SAUVEGARDEE")
        val modeLecture = partieJsonStr != null
        val partieSauvegardee = if (modeLecture) org.json.JSONObject(partieJsonStr!!) else null

        // Si on vient de l'historique, on récupère les noms depuis la sauvegarde
        val joueurs = if (modeLecture) {
            val res = partieSauvegardee!!.getJSONArray("resultats")
            ArrayList<String>().apply {
                for (i in 0 until res.length()) add(res.getJSONObject(i).getString("nom"))
            }
        } else {
            intent.getStringArrayListExtra("LISTE_JOUEURS") ?: arrayListOf("J1", "J2")
        }

        val casesPoints = Array(6) { mutableListOf<EditText>() }
        val textesTotaux = mutableListOf<TextView>()

        // Ligne 0 : Noms des joueurs (sur 1 seule ligne, sans décalage négatif qui coupe à gauche)
        val ligneNoms = creerLigne(poidsHauteur = 1.15f).apply {
            translationY = 3f * resources.displayMetrics.density
        }
        for (col in 0 until 6) {
            val tvNom = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                gravity = Gravity.CENTER
                setPadding(2, 0, 2, 0)
                text = if (col < joueurs.size) joueurs[col].replace("\n", " ").trim() else ""
                setTextColor("#131A38".toColorInt())
                setTypeface(null, Typeface.BOLD)
                maxLines = 1 // Garde uniquement maxLines = 1 (NE PAS mettre isSingleLine = true)
                TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    this, 5, 11, 1, TypedValue.COMPLEX_UNIT_SP
                )
            }
            ligneNoms.addView(tvNom)
        }

        grille.addView(ligneNoms)



        // Lignes 1 à 9 : Cartes 1 à 8 + Sanctuaires (ligne 9)
        for (ligne in 1..9) {
            val row = creerLigne(poidsHauteur = 1.0f)
            for (col in 0 until 6) {
                val actif = col < joueurs.size
                val editScore = EditText(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    background = null
                    gravity = Gravity.CENTER
                    setPadding(0, 0, 0, 0)
                    inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
                    setTextColor("#131A38".toColorInt())
                    textSize = 14f
                    isEnabled = actif
                }

                if (actif) {
                    casesPoints[col].add(editScore)
                    editScore.addTextChangedListener(object : TextWatcher {
                        override fun afterTextChanged(s: Editable?) {
                            val somme = casesPoints[col].sumOf { it.text.toString().toIntOrNull() ?: 0 }
                            textesTotaux[col].text = somme.toString()
                        }
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                    })
                }
                row.addView(editScore)
            }
            grille.addView(row)
        }

        // Ligne 10 : Totaux dans les cases orange T
        val ligneTotaux = creerLigne(poidsHauteur = 1.15f)
        for (col in 0 until 6) {
            val tvTotal = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                gravity = Gravity.CENTER
                text = if (col < joueurs.size) "0" else ""
                setTextColor("#131A38".toColorInt())
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
            }
            textesTotaux.add(tvTotal)
            ligneTotaux.addView(tvTotal)
        }
        grille.addView(ligneTotaux)
        val btnSauvegarder = findViewById<android.widget.Button>(R.id.btnSauvegarder)
        if (modeLecture) {
            btnSauvegarder.visibility = android.view.View.GONE
            val res = partieSauvegardee!!.getJSONArray("resultats")
            for (col in 0 until res.length()) {
                val joueurObj = res.getJSONObject(col)
                val lignes = joueurObj.optJSONArray("lignes")
                if (lignes != null) {
                    for (r in 0 until lignes.length()) {
                        casesPoints[col][r].setText(lignes.getString(r))
                        casesPoints[col][r].isEnabled = false
                    }
                }
            }
        }

        btnSauvegarder.setOnClickListener {
            val prefs = getSharedPreferences("SocityGamePrefs", MODE_PRIVATE)
            val ancienHistorique = prefs.getString("HISTORIQUE_PARTIES", "[]")
            val listeParties = org.json.JSONArray(ancienHistorique)

            val partie = org.json.JSONObject().apply {
                put("jeu", "Faraway")
                put("date", java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date()))

                val scoresJoueurs = org.json.JSONArray()
                for (col in joueurs.indices) {
                    // Sauvegarde les 9 cases (cartes 1 à 8 + sanctuaires) de ce joueur
                    val lignesJson = org.json.JSONArray()
                    for (edit in casesPoints[col]) {
                        lignesJson.put(edit.text.toString())
                    }

                    val joueurObj = org.json.JSONObject().apply {
                        put("nom", joueurs[col])
                        put("score", textesTotaux[col].text.toString().toIntOrNull() ?: 0)
                        put("lignes", lignesJson)
                    }
                    scoresJoueurs.put(joueurObj)
                }
                put("resultats", scoresJoueurs)
            }

            listeParties.put(partie)
            prefs.edit().putString("HISTORIQUE_PARTIES", listeParties.toString()).apply()

            android.widget.Toast.makeText(this, "Fiche complète sauvegardée !", android.widget.Toast.LENGTH_SHORT).show()
        }


    }

    private fun creerLigne(poidsHauteur: Float): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                poidsHauteur
            )
        }
    }

}
