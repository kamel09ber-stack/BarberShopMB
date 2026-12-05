package com.lesfreresberber.barbershopmb

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("barber_mb", MODE_PRIVATE) }
    private val bookings = mutableSetOf<String>()
    private var french = false
    private var hommePrice = 400
    private var enfantPrice = 300
    private var barber = "Kamel"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hommePrice = prefs.getInt("homme", 400)
        enfantPrice = prefs.getInt("enfant", 300)
        showHome()
    }

    private fun label(ar: String, fr: String) = if (french) fr else ar
    private fun page(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(28, 24, 28, 24)
        setBackgroundColor(Color.rgb(12, 24, 25))
    }
    private fun text(s: String, size: Float = 18f, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(Color.WHITE)
        if (bold) setTypeface(null, 1)
        setPadding(0, 10, 0, 10)
    }
    private fun button(s: String, action: () -> Unit) = Button(this).apply {
        text = s; setOnClickListener { action() }
    }
    private fun showHome() {
        val root = page()
        root.addView(text("BARBER SHOP MB", 28f, true))
        root.addView(text("LES FRÈRES BERBER", 19f, true))
        root.addView(text(label("حلاقة رجالية • احجز موعدك", "Coiffure homme • Réservez votre rendez-vous")))
        root.addView(button(if (french) "العربية" else "Français") { french = !french; showHome() })
        root.addView(button(label("حجز موعد", "Réserver")) { showBooking() })
        root.addView(button(label("لوحة المالك", "Espace propriétaire")) { showOwner() })
        root.addView(text(label("هاتف WhatsApp: 0675511470", "WhatsApp : 0675511470")))
        setContentView(ScrollView(this).apply { addView(root) })
    }
    private fun showBooking() {
        val root = page()
        root.addView(text(label("طلب حجز موعد", "Demande de réservation"), 24f, true))
        val name = EditText(this).apply { hint = label("اسم الزبون", "Nom du client") }
        val phone = EditText(this).apply { hint = label("رقم الهاتف", "Téléphone"); inputType = InputType.TYPE_CLASS_PHONE }
        val service = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Coupe Homme — $hommePrice DA", "Enfant — $enfantPrice DA"))
        }
        val barberPick = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Kamel", "Barber 2"))
        }
        val date = EditText(this).apply { hint = label("التاريخ (مثال 2026-12-10)", "Date (AAAA-MM-JJ)") }
        val time = EditText(this).apply { hint = label("الساعة (مثال 10:00)", "Heure (ex. 10:00)") }
        listOf(name, phone, service, barberPick, date, time).forEach { root.addView(it) }
        root.addView(button(label("إرسال طلب الحجز عبر WhatsApp", "Envoyer la demande via WhatsApp")) {
            val n=name.text.toString().trim(); val p=phone.text.toString().trim()
            val d=date.text.toString().trim(); val t=time.text.toString().trim()
            if (n.isEmpty() || p.isEmpty() || d.isEmpty() || t.isEmpty()) {
                Toast.makeText(this, label("أكمل جميع المعلومات", "Remplissez tous les champs"), Toast.LENGTH_LONG).show()
            } else {
                val b=barberPick.selectedItem.toString()
                val key="$d|$t|$b"
                if (bookings.contains(key)) {
                    Toast.makeText(this, label("هذا التوقيت محجوز على هذا الحلاق", "Créneau déjà pris pour ce coiffeur"), Toast.LENGTH_LONG).show()
                } else {
                    bookings.add(key)
                    val msg = "طلب حجز BARBER SHOP MB%0Aالاسم: $n%0Aالهاتف: $p%0Aالخدمة: ${service.selectedItem}%0Aالحلاق: $b%0Aالتاريخ: $d%0Aالساعة: $t%0Aالحالة: في انتظار موافقة المالك"
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/213675511470?text=$msg")))
                }
            }
        })
        root.addView(button(label("رجوع", "Retour")) { showHome() })
        setContentView(ScrollView(this).apply { addView(root) })
    }
    private fun showOwner() {
        val root=page()
        root.addView(text(label("لوحة تحكم المالك", "Administration propriétaire"), 24f, true))
        root.addView(text(label("الأسعار الحالية", "Tarifs actuels")))
        val homme=EditText(this).apply { hint="Coupe Homme"; setText(hommePrice.toString()); inputType=InputType.TYPE_CLASS_NUMBER }
        val enfant=EditText(this).apply { hint="Enfant"; setText(enfantPrice.toString()); inputType=InputType.TYPE_CLASS_NUMBER }
        root.addView(homme); root.addView(enfant)
        root.addView(button(label("حفظ الأسعار", "Enregistrer les tarifs")) {
            hommePrice=homme.text.toString().toIntOrNull() ?: hommePrice
            enfantPrice=enfant.text.toString().toIntOrNull() ?: enfantPrice
            prefs.edit().putInt("homme", hommePrice).putInt("enfant", enfantPrice).apply()
            Toast.makeText(this, label("تم حفظ الأسعار", "Tarifs enregistrés"), Toast.LENGTH_SHORT).show()
        })
        root.addView(text(label("الحلاقون: Kamel و Barber 2", "Coiffeurs : Kamel et Barber 2")))
        root.addView(text(label("مهم: هذه نسخة أولية؛ الحجز محفوظ محلياً على هذا الهاتف فقط. يلزم ربط قاعدة بيانات مشتركة لمنع الحجز المكرر بين هواتف الزبائن.", "Important : prototype local uniquement. Une base de données partagée est nécessaire pour bloquer les créneaux entre plusieurs téléphones."), 14f))
        root.addView(button(label("رجوع", "Retour")) { showHome() })
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
