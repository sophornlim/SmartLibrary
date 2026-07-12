package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userRole = intent.getStringExtra("USER_ROLE") ?: "user"
        val userName = intent.getStringExtra("USER_NAME") ?: "User"

        // If normal user accidentally reaches here, redirect to Catalog
        if (userRole != "admin") {
            val intent = Intent(this, BookListActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_ROLE", userRole)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_dashboard)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_profile -> {
                    val profileIntent = Intent(this, ProfileActivity::class.java)
                    profileIntent.putExtra("USER_NAME", userName)
                    profileIntent.putExtra("USER_ROLE", userRole)
                    startActivity(profileIntent)
                    true
                }
                else -> false
            }
        }

        findViewById<TextView>(R.id.tvGreeting).text = getString(R.string.welcome_back, userName)

        val profileItem = toolbar.menu.findItem(R.id.action_profile)
        val actionView = profileItem.actionView
        val ivAvatar = actionView?.findViewById<ImageView>(R.id.ivToolbarAvatar)
        ivAvatar?.load(getString(R.string.dummy_avatar_url)) {
            crossfade(enable = true)
            placeholder(R.drawable.ic_person)
        }

        actionView?.setOnClickListener {
            val profileIntent = Intent(this, ProfileActivity::class.java)
            profileIntent.putExtra("USER_NAME", userName)
            profileIntent.putExtra("USER_ROLE", userRole)
            startActivity(profileIntent)
        }

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            selectedItemId = R.id.nav_dashboard
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> true
                    R.id.nav_catalog -> {
                        startActivity(
                            Intent(this@DashboardActivity, BookListActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            },
                        )
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(
                            Intent(this@DashboardActivity, InventoryActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            },
                        )
                        finish()
                        true
                    }
                    R.id.nav_activity -> {
                        startActivity(
                            Intent(this@DashboardActivity, ActivityActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            },
                        )
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
    }
}
