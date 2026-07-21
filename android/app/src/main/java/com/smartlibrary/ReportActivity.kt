package com.smartlibrary

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.smartlibrary.util.SessionManager
import com.smartlibrary.data.api.SupabaseClient
import com.smartlibrary.data.api.BorrowsBooksResponse
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class ReportActivity : AppCompatActivity() {

    private lateinit var tvTotalBorrows: TextView
    private lateinit var tvActiveLoans: TextView
    private lateinit var layoutStats: View
    
    private var currentBorrows: List<BorrowsBooksResponse> = emptyList()
    private var selectedPeriod: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        tvTotalBorrows = findViewById(R.id.tvTotalBorrows)
        tvActiveLoans = findViewById(R.id.tvActiveLoans)
        layoutStats = findViewById(R.id.layoutStats)

        setupSpinners()

        findViewById<MaterialButton>(R.id.btnGenerateReport).setOnClickListener {
            generateStats()
        }

        findViewById<MaterialButton>(R.id.btnExportPdf).setOnClickListener {
            exportToPdf()
        }

        findViewById<MaterialButton>(R.id.btnPrint).setOnClickListener {
            printReport()
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val sessionManager = SessionManager(this)
        val userRole = sessionManager.getUserRole() ?: "user"

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            val isAdmin = userRole.equals("admin", ignoreCase = true) || userRole.equals("superadmin", ignoreCase = true)
            
            menu.clear()
            if (isAdmin) {
                inflateMenu(R.menu.bottom_nav_menu)
            } else {
                inflateMenu(R.menu.bottom_nav_user_menu)
            }

            selectedItemId = R.id.nav_reports
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(Intent(this@ReportActivity, DashboardActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@ReportActivity, BookListActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@ReportActivity, InventoryActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_reports -> true
                    R.id.nav_activity -> {
                        startActivity(Intent(this@ReportActivity, ActivityActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_settings -> {
                        startActivity(Intent(this@ReportActivity, SettingsActivity::class.java))
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun setupSpinners() {
        val months = arrayOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val monthAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, months)
        findViewById<AutoCompleteTextView>(R.id.autoMonth).setAdapter(monthAdapter)

        val years = (2023..2026).map { it.toString() }.toTypedArray()
        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, years)
        findViewById<AutoCompleteTextView>(R.id.autoYear).setAdapter(yearAdapter)
    }

    private fun generateStats() {
        val monthStr = findViewById<AutoCompleteTextView>(R.id.autoMonth).text.toString()
        val yearStr = findViewById<AutoCompleteTextView>(R.id.autoYear).text.toString()

        if (monthStr.isEmpty() || yearStr.isEmpty()) {
            Toast.makeText(this, "Please select month and year", Toast.LENGTH_SHORT).show()
            return
        }

        val monthIdx = arrayOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December").indexOf(monthStr) + 1
        val monthFormatted = String.format(java.util.Locale.US, "%02d", monthIdx)
        selectedPeriod = "$monthStr $yearStr"

        lifecycleScope.launch {
            try {
                val supabase = SupabaseClient.client
                // Fetch all borrows for the selected period
                // Assuming date format is YYYY-MM-DD
                val result = supabase.postgrest.from("borrows")
                    .select(columns = Columns.raw("*, book:books(*)"))
                    .decodeList<BorrowsBooksResponse>()

                // Filter in memory for simplicity (Supabase filtering for parts of strings is possible but this is safer for now)
                currentBorrows = result.filter { it.borrowDate.startsWith("$yearStr-$monthFormatted") }

                tvTotalBorrows.text = currentBorrows.size.toString()
                tvActiveLoans.text = currentBorrows.count { it.status == "BORROWED" }.toString()
                
                layoutStats.visibility = View.VISIBLE
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun exportToPdf() {
        if (currentBorrows.isEmpty()) return

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        paint.color = Color.BLACK
        paint.textSize = 24f
        canvas.drawText("Library Borrow Report", 20f, 50f, paint)
        
        paint.textSize = 16f
        canvas.drawText("Period: $selectedPeriod", 20f, 80f, paint)
        canvas.drawText("Total Borrows: ${currentBorrows.size}", 20f, 110f, paint)
        
        paint.textSize = 12f
        var y = 150f
        canvas.drawText("User | Book | Date", 20f, y, paint)
        y += 20f
        canvas.drawLine(20f, y, 550f, y, paint)
        y += 20f

        currentBorrows.take(20).forEach { borrow ->
            val text = "${borrow.user?.email ?: "Unknown"} | ${borrow.book.title} | ${borrow.borrowDate}"
            canvas.drawText(text, 20f, y, paint)
            y += 20f
        }

        pdfDocument.finishPage(page)

        val file = File(getExternalFilesDir(null), "Library_Report_${System.currentTimeMillis()}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun printReport() {
        val jobName = "${getString(R.string.app_name)} Report"
        
        // For actual printing we would need a proper PrintAdapter
        // For now we'll just show a toast that print is initiated
        Toast.makeText(this, "Preparing print job: $jobName", Toast.LENGTH_SHORT).show()
        
        // To implement full printing, we'd need a class extending PrintDocumentAdapter
    }
}
