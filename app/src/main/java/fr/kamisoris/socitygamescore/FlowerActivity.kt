package fr.kamisoris.socitygamescore

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import androidx.core.widget.TextViewCompat
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FlowerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_flower)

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

        val casesPoints = Array(4) { mutableListOf<EditText>() }
        val textesTotaux = mutableListOf<TextView>()

        // Ligne 0 : Noms des joueurs
        val ligneNoms = creerLigne()
        for (col in 0 until 4) {
            val nomNettoye = if (col < joueurs.size) joueurs[col].replace("\n", " ").trim() else ""
            val cellule = creerCellule()
            val tvNom = TextView(this).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                gravity = Gravity.CENTER
                includeFontPadding = false
                val margeInt = (6 * resources.displayMetrics.density).toInt()
                setPadding(margeInt, 0, margeInt, 0)
                text = nomNettoye
                setTextColor("#131A38".toColorInt())
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    this, 5, 11, 1, TypedValue.COMPLEX_UNIT_SP
                )
            }
            cellule.addView(tvNom)
            ligneNoms.addView(cellule)
        }
        grille.addView(ligneNoms)

        // Lignes 1 à 6 : Croix (1), Bleu (2), Jaune (3), Rouge (4), Vert (5), Papillons (6)
        for (ligne in 1..6) {
            val row = creerLigne()
            for (col in 0 until 4) {
                val actif = col < joueurs.size
                val cellule = creerCellule()
                val editScore = EditText(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                    background = null
                    minHeight = 0
                    minWidth = 0
                    gravity = Gravity.CENTER
                    includeFontPadding = false
                    setPadding(0, 0, 0, 0)
                    inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
                    setTextColor("#131A38".toColorInt())
                    textSize = 15f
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
                cellule.addView(editScore)
                row.addView(cellule)
            }
            grille.addView(row)
        }

        // Ligne 7 : Totaux dans les 4 cases TOTAL en bas
        val ligneTotaux = creerLigne()
        for (col in 0 until 4) {
            val cellule = creerCellule()
            val tvTotal = TextView(this).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
                gravity = Gravity.CENTER
                includeFontPadding = false
                text = if (col < joueurs.size) "0" else ""
                setTextColor("#131A38".toColorInt())
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
            }
            textesTotaux.add(tvTotal)
            cellule.addView(tvTotal)
            ligneTotaux.addView(cellule)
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
                put("jeu", "Flowers")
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

    private fun creerCellule(): FrameLayout {
        return FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1.0f
            )
        }
    }
}
