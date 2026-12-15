package id.ac.uns.student.soilsense

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val green = Color.rgb(30, 125, 78)
    private val darkGreen = Color.rgb(20, 75, 50)
    private val backgroundColor = Color.rgb(243, 248, 245)

    private val inputs = mutableMapOf<String, EditText>()
    private val valueViews = mutableMapOf<String, TextView>()

    private lateinit var cropSpinner: Spinner
    private lateinit var analysisText: TextView
    private lateinit var recommendationText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createDashboard()
    }

    private fun createDashboard() {

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(backgroundColor)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 30)
        }

        scroll.addView(root)
        setContentView(scroll)

        addText(root, "SoilSense", 30, darkGreen, true)
        addText(
            root,
            "SMART SOIL MONITORING",
            12,
            green,
            true
        )

        space(root, 18)

        val welcome = card()
        addText(welcome, "Selamat Datang!", 20, darkGreen, true)
        addText(
            welcome,
            "Pantau kondisi tanah dan dapatkan rekomendasi pemupukan sesuai kebutuhan tanaman.",
            14,
            Color.DKGRAY,
            false
        )
        root.addView(welcome)

        space(root, 22)

        addText(root, "Dashboard Pengukuran", 20, darkGreen, true)
        addText(
            root,
            "Hasil pengukuran kondisi tanah",
            13,
            Color.GRAY,
            false
        )

        space(root, 10)

        val grid = android.widget.GridLayout(this).apply {
            columnCount = 2
        }

        val parameters = listOf(
            Triple("Kelembapan", "moisture", "%"),
            Triple("Suhu Tanah", "temperature", "°C"),
            Triple("pH Tanah", "ph", "pH"),
            Triple("EC", "ec", "µS/cm"),
            Triple("Nitrogen (N)", "n", "mg/kg"),
            Triple("Fosfor (P)", "p", "mg/kg"),
            Triple("Kalium (K)", "k", "mg/kg"),
            Triple("Kesuburan", "fertility", "")
        )

        parameters.forEach { item ->

            val box = card()

            addText(box, item.first, 13, Color.GRAY, false)

            val value = TextView(this).apply {
                text = "-- ${item.third}"
                textSize = 21f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(green)
            }

            valueViews[item.second] = value
            box.addView(value)

            val params = android.widget.GridLayout.LayoutParams().apply {
                width = 0
                height = android.widget.GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = android.widget.GridLayout.spec(
                    android.widget.GridLayout.UNDEFINED,
                    1f
                )
                setMargins(5, 5, 5, 5)
            }

            grid.addView(box, params)
        }

        root.addView(grid)

        space(root, 22)

        addText(root, "Input Data Tanah", 20, darkGreen, true)

        val fields = listOf(
            Triple("Kelembapan", "moisture", "%"),
            Triple("Suhu Tanah", "temperature", "°C"),
            Triple("pH Tanah", "ph", "pH"),
            Triple("EC", "ec", "µS/cm"),
            Triple("Nitrogen (N)", "n", "mg/kg"),
            Triple("Fosfor (P)", "p", "mg/kg"),
            Triple("Kalium (K)", "k", "mg/kg")
        )

        fields.forEach { field ->

            val box = card()

            addText(box, field.first, 14, darkGreen, true)

            val input = EditText(this).apply {
                hint = "Masukkan nilai ${field.third}"
                textSize = 15f
                inputType =
                    InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
                setSingleLine(true)
            }

            inputs[field.second] = input
            box.addView(input)
            root.addView(box)

            space(root, 7)
        }

        space(root, 12)

        addText(root, "Pilih Jenis Tanaman", 18, darkGreen, true)

        cropSpinner = Spinner(this)

        val crops = listOf(
            "Padi",
            "Jagung",
            "Kedelai",
            "Cabai",
            "Tomat"
        )

        cropSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            crops
        )

        root.addView(cropSpinner)

        space(root, 15)

        val analyzeButton = Button(this).apply {
            text = "ANALISIS TANAH"
            setTextColor(Color.WHITE)
            setBackgroundColor(green)

            setOnClickListener {
                analyzeSoil()
            }
        }

        root.addView(analyzeButton)

        space(root, 22)

        addText(root, "Hasil Analisis", 20, darkGreen, true)

        val analysisCard = card()

        analysisText = TextView(this).apply {
            text = "Masukkan data tanah untuk memulai analisis."
            textSize = 14f
            setTextColor(darkGreen)
        }

        analysisCard.addView(analysisText)
        root.addView(analysisCard)

        space(root, 20)

        addText(root, "Rekomendasi Pupuk", 20, darkGreen, true)

        val recommendationCard = card()

        recommendationText = TextView(this).apply {
            text = "Rekomendasi pupuk akan muncul setelah analisis."
            textSize = 14f
            setTextColor(darkGreen)
        }

        recommendationCard.addView(recommendationText)
        root.addView(recommendationCard)

        space(root, 25)

        addText(
            root,
            "SoilSense | Smart Agriculture",
            12,
            Color.GRAY,
            false
        )
    }

    private fun analyzeSoil() {

        val data = mutableMapOf<String, Double>()

        for ((key, input) in inputs) {

            val value = input.text.toString().toDoubleOrNull()

            if (value == null) {
                Toast.makeText(
                    this,
                    "Lengkapi semua data terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            data[key] = value
        }

        val moisture = data["moisture"]!!
        val temperature = data["temperature"]!!
        val ph = data["ph"]!!
        val ec = data["ec"]!!
        val n = data["n"]!!
        val p = data["p"]!!
        val k = data["k"]!!

        if (
            moisture !in 0.0..100.0 ||
            temperature !in -10.0..80.0 ||
            ph !in 0.0..14.0 ||
            ec < 0 || n < 0 || p < 0 || k < 0
        ) {
            Toast.makeText(
                this,
                "Periksa kembali nilai yang dimasukkan",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val crop = cropSpinner.selectedItem.toString()

        val lowCount = listOf(n, p, k).count { it < 10 }

        val fertility = when (lowCount) {
            0 -> "Baik*"
            1 -> "Sedang*"
            else -> "Perlu perhatian*"
        }

        valueViews["moisture"]?.text = "$moisture %"
        valueViews["temperature"]?.text = "$temperature °C"
        valueViews["ph"]?.text = "$ph pH"
        valueViews["ec"]?.text = "$ec"
        valueViews["n"]?.text = "$n mg/kg"
        valueViews["p"]?.text = "$p mg/kg"
        valueViews["k"]?.text = "$k mg/kg"
        valueViews["fertility"]?.text = fertility

        analysisText.text = """
            Tanaman: $crop

            pH Tanah: ${phStatus(ph)}
            Kelembapan: ${moistureStatus(moisture)}
            Suhu: $temperature °C
            EC: $ec µS/cm

            Nitrogen (N): ${nutrientStatus(n)}
            Fosfor (P): ${nutrientStatus(p)}
            Kalium (K): ${nutrientStatus(k)}

            *Indikasi kesuburan berdasarkan simulasi sederhana NPK.
        """.trimIndent()

        recommendationText.text = getRecommendation(
            crop, ph, moisture, n, p, k
        )
    }

    private fun phStatus(ph: Double): String {
        return when {
            ph < 5.5 -> "Asam"
            ph <= 7.0 -> "Relatif netral"
            else -> "Basa"
        }
    }

    private fun moistureStatus(value: Double): String {
        return when {
            value < 30 -> "Rendah"
            value < 70 -> "Sedang"
            else -> "Tinggi"
        }
    }

    private fun nutrientStatus(value: Double): String {
        return when {
            value < 10 -> "Indikasi rendah"
            value < 25 -> "Indikasi sedang"
            else -> "Indikasi tinggi"
        }
    }

    private fun getRecommendation(
        crop: String,
        ph: Double,
        moisture: Double,
        n: Double,
        p: Double,
        k: Double
    ): String {

        val result = StringBuilder()

        result.append("TANAMAN: $crop\n\n")
        result.append("1. Rekomendasi unsur hara\n")

        if (n < 10) {
            result.append(
                "• Nitrogen terindikasi rendah: evaluasi kebutuhan urea atau pupuk sumber N.\n"
            )
        }

        if (p < 10) {
            result.append(
                "• Fosfor terindikasi rendah: evaluasi kebutuhan SP-36 atau pupuk sumber P.\n"
            )
        }

        if (k < 10) {
            result.append(
                "• Kalium terindikasi rendah: evaluasi kebutuhan KCl atau pupuk sumber K.\n"
            )
        }

        if (n >= 10 && p >= 10 && k >= 10) {
            result.append(
                "• Tidak ada unsur NPK yang terindikasi rendah menurut ambang simulasi.\n"
            )
        }

        result.append("\n2. Kondisi tanah\n")

        if (ph < 5.5) {
            result.append(
                "• Tanah cenderung asam. Evaluasi kebutuhan kapur pertanian berdasarkan uji tanah.\n"
            )
        } else if (ph > 7.0) {
            result.append(
                "• Tanah cenderung basa. Periksa ketersediaan unsur hara.\n"
            )
        } else {
            result.append(
                "• pH relatif netral.\n"
            )
        }

        if (moisture < 30) {
            result.append(
                "• Kelembapan rendah. Periksa kebutuhan pengairan.\n"
            )
        } else if (moisture > 70) {
            result.append(
                "• Kelembapan tinggi. Periksa drainase lahan.\n"
            )
        }

        result.append("\n3. Saran berdasarkan tanaman\n")

        val advice = when (crop) {
            "Padi" ->
                "Perhatikan pembagian pupuk N sesuai fase pertumbuhan."
            "Jagung" ->
                "Perhatikan kebutuhan N pada fase vegetatif serta P dan K."
            "Kedelai" ->
                "Perhatikan kecukupan P dan K serta hindari N berlebihan."
            "Cabai" ->
                "Perhatikan keseimbangan NPK selama pembungaan dan pembuahan."
            else ->
                "Perhatikan keseimbangan NPK selama pertumbuhan dan pembentukan buah."
        }

        result.append("• $advice\n")

        result.append(
            "\nCatatan: dosis kg/ha belum ditetapkan. Penentuan dosis memerlukan validasi satuan dan metode uji sensor, jenis tanah, target hasil, serta rekomendasi pemupukan setempat."
        )

        return result.toString()
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 15, 16, 15)

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 22f
            }
        }
    }

    private fun addText(
        parent: LinearLayout,
        text: String,
        size: Int,
        color: Int,
        bold: Boolean
    ) {
        val view = TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }
        }

        parent.addView(view)
    }

    private fun space(
        parent: LinearLayout,
        height: Int
    ) {
        parent.addView(
            android.view.View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }
}
