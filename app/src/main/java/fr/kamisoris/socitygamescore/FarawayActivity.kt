package fr.kamisoris.socitygamescore

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FarawayActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faraway)

        val grille = findViewById<LinearLayout>(R.id.grillescore)
        val partieJsonStr = intent.getStringExtra("PARTIE_SAUVEGARDEE")
        val modeLecture = partieJsonStr != null
        val partieSauvegardee = if (modeLecture) JSONObject(partieJsonStr) else null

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

        // Ligne 0 : Noms des joueurs
        val ligneNoms = creerLigne()
        for (col in 0 until 6) {
            val nomNettoye = if (col < joueurs.size) joueurs[col].replace("\n", " ").trim() else ""
            val tvNom = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                gravity = Gravity.CENTER
                includeFontPadding = false
                text = nomNettoye
                setTextColor("#131A38".toColorInt())
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                textSize = when {
                    nomNettoye.length > 9 -> 8f
                    nomNettoye.length > 6 -> 10f
                    else -> 12f
                }
            }
            ligneNoms.addView(tvNom)
        }
        grille.addView(ligneNoms)

        // Lignes 1 à 9 : Cartes 1 à 8 + Sanctuaires (ligne 9)
        for (ligne in 1..9) {
            val row = creerLigne()
            for (col in 0 until 6) {
                val actif = col < joueurs.size
                val editScore = EditText(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    background = null
                    minHeight = 0
                    minWidth = 0
                    gravity = Gravity.CENTER
                    includeFontPadding = false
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
        val ligneTotaux = creerLigne()
        for (col in 0 until 6) {
            val tvTotal = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                gravity = Gravity.CENTER
                includeFontPadding = false
                text = if (col < joueurs.size) "0" else ""
                setTextColor("#131A38".toColorInt())
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
            }
            textesTotaux.add(tvTotal)
            ligneTotaux.addView(tvTotal)
        }
        grille.addView(ligneTotaux)

        val btnSauvegarder = findViewById<Button>(R.id.btnSauvegarder)
        if (modeLecture) {
            btnSauvegarder.visibility = View.GONE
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
            val listeParties = JSONArray(ancienHistorique)

            val partie = JSONObject().apply {
                put("jeu", "Faraway")
                put("date", SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()))

                val scoresJoueurs = JSONArray()
                for (col in joueurs.indices) {
                    val lignesJson = JSONArray()
                    for (edit in casesPoints[col]) {
                        lignesJson.put(edit.text.toString())
                    }

                    val joueurObj = JSONObject().apply {
                        put("nom", joueurs[col])
                        put("score", textesTotaux[col].text.toString().toIntOrNull() ?: 0)
                        put("lignes", lignesJson)
                    }
                    scoresJoueurs.put(joueurObj)
                }
                put("resultats", scoresJoueurs)
            }

            listeParties.put(partie)
            prefs.edit { putString("HISTORIQUE_PARTIES", listeParties.toString()) }

            Toast.makeText(this, "Fiche complète sauvegardée !", Toast.LENGTH_SHORT).show()
        }
    }

    private fun creerLigne(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
        }
    }
}
