package com.smartlibrary

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

class ActivityActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_activity)

        val userName = intent.getStringExtra("USER_NAME") ?: "User"
        val userRole = intent.getStringExtra("USER_ROLE") ?: "user"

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

        findViewById<BottomNavigationView>(R.id.bottom_navigation).apply {
            selectedItemId = R.id.nav_activity
            setOnItemSelectedListener { item ->
                if (item.itemId == selectedItemId) return@setOnItemSelectedListener true

                when (item.itemId) {
                    R.id.nav_dashboard -> {
                        startActivity(
                            Intent(this@ActivityActivity, DashboardActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            },
                        )
                        finish()
                        true
                    }
                    R.id.nav_catalog -> {
                        startActivity(
                            Intent(this@ActivityActivity, BookListActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            },
                        )
                        finish()
                        true
                    }
                    R.id.nav_inventory -> {
                        startActivity(
                            Intent(this@ActivityActivity, InventoryActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("USER_ROLE", userRole)
                            },
                        )
                        finish()
                        true
                    }
                    R.id.nav_activity -> true
                    else -> false
                }
            }
        }
    }
}
