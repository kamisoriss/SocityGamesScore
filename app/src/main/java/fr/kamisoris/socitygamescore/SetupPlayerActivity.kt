package fr.kamisoris.socitygamescore

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SetupPlayerActivity : AppCompatActivity()
{
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setupplayer)
        val editNbJoueurs = findViewById<EditText>(R.id.numberplayer)
        val conteneurNoms = findViewById<LinearLayout>(R.id.playernamefield)
        val btnValider = findViewById<Button>(R.id.validatesetupplayer)
        // 1. Génère les champs dès qu'on tape un chiffre entre 2 et 6
        editNbJoueurs.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                conteneurNoms.removeAllViews()
                val nb = s.toString().toIntOrNull() ?: return

                if (nb in 2..6) {
                    for (i in 1..nb) {
                        val champNom = EditText(this@SetupPlayerActivity)
                        champNom.hint = "Joueur $i"
                        champNom.textSize = 18f
                        champNom.minHeight = 48

                        val params = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        params.setMargins(0, 8, 0, 8)
                        champNom.layoutParams = params

                        conteneurNoms.addView(champNom)
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        // 2. Valide et envoie les prénoms vers FarawayActivity
        btnValider.setOnClickListener {
            val nb = editNbJoueurs.text.toString().toIntOrNull() ?: 0
            if (nb !in 2..6) {
                Toast.makeText(this, "Entrez un nombre de joueurs entre 2 et 6", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val listeNoms = ArrayList<String>()
            for (i in 0 until conteneurNoms.childCount) {
                val champ = conteneurNoms.getChildAt(i) as EditText
                val nom = champ.text.toString().trim()
                listeNoms.add(if (nom.isEmpty()) "Joueur ${i + 1}" else nom)
            }

            val intent = Intent(this, FarawayActivity::class.java)
            intent.putStringArrayListExtra("LISTE_JOUEURS", listeNoms)
            startActivity(intent)
        }
    }
}