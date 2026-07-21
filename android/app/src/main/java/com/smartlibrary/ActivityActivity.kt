package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.smartlibrary.adapter.BorrowAdapter
import com.smartlibrary.data.api.SupabaseClient
import com.smartlibrary.data.api.BorrowsBooksResponse
import com.smartlibrary.util.SessionManager
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.launch

class ActivityActivity : AppCompatActivity() {

    private lateinit var adapter: BorrowAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_activity)

        sessionManager = SessionManager(this)
        val userName = sessionManager.getUserName() ?: "User"
        val userRole = sessionManager.getUserRole() ?: "user"
        val userId = sessionManager.getUserId() ?: "1"

        val rvHistory = findViewById<RecyclerView>(R.id.rvBorrowHistory)
        rvHistory.layoutManager = LinearLayoutManager(this)
        adapter = BorrowAdapter(emptyList())
        rvHistory.adapter = adapter

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }
        toolbar.inflateMenu(R.menu.catalog_menu)

        val profileItem = toolbar.menu.findItem(R.id.action_profile)
        val actionView = profileItem.actionView
        val ivAvatar = actionView?.findViewById<ImageView>(R.id.ivToolbarAvatar)
        ivAvatar?.load(getString(R.string.dummy_avatar_url)) {
            crossfade(enable = true)
            placeholder(R.drawable.ic_person)
        }

        actionView?.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_ROLE", userRole)
            startActivity(intent)
        }

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.putExtra("USER_NAME", userName)
                    intent.putExtra("USER_ROLE", userRole)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }

        // Setup RecyclerView for history (replacing the ScrollView content dynamically or adding to it)
        // For simplicity, I'll find the first LinearLayout in the NestedScrollView and add a RV
        // But since I don't want to change the XML too much, I'll just clear the dummy cards if possible
        // or just append to it. 
        // Better: I'll update activity_activity.xml to have a RecyclerView.
        
        fetchBorrowHistory(userId)

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            val isAdmin = userRole.equals("admin", ignoreCase = true) || userRole.equals("superadmin", ignoreCase = true)
            
            menu.clear()
            if (isAdmin) {
                inflateMenu(R.menu.bottom_nav_menu)
            } else {
                inflateMenu(R.menu.bottom_nav_user_menu)
            }

            selectedItemId = R.id.nav_activity
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(Intent(this@ActivityActivity, DashboardActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(Intent(this@ActivityActivity, BookListActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(Intent(this@ActivityActivity, InventoryActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_reports -> {
                        startActivity(Intent(this@ActivityActivity, ReportActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_activity -> true
                    R.id.nav_settings -> {
                        startActivity(Intent(this@ActivityActivity, SettingsActivity::class.java))
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun fetchBorrowHistory(userId: String) {
        lifecycleScope.launch {
            try {
                val supabase = SupabaseClient.client
                // Join borrows with books to get book details
                val borrows = supabase.postgrest.from("borrows")
                    .select(columns = Columns.raw("*, book:books(*)")) {
                        filter {
                            eq("user_id", userId)
                        }
                    }.decodeList<BorrowsBooksResponse>()
                
                adapter.updateBorrows(borrows)
            } catch (e: Exception) {
                Toast.makeText(this@ActivityActivity, "Error loading history: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
