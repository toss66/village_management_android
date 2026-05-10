package com.village.mgt2026.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.village.mgt2026.VillageApplication
import com.village.mgt2026.databinding.ActivityChangeUserInfoBinding

class ChangeUserInfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChangeUserInfoBinding

    private var name = ""
    private var account = ""
    private var phone = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeUserInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserInfo()
        setupClickListeners()
    }

    private fun loadUserInfo() {
        val userInfoJson = VillageApplication.instance.getUserInfo()
        if (userInfoJson.isNullOrEmpty()) return

        try {
            val userInfo = Gson().fromJson(userInfoJson, JsonObject::class.java)
            name = userInfo.get("name")?.asString ?: ""
            account = userInfo.get("account")?.asString ?: ""
            phone = userInfo.get("phone")?.asString ?: ""

            binding.etName.setText(name)
            binding.etAccount.setText(account)
            binding.etPhone.setText(phone)
        } catch (e: Exception) {
        }
    }

    private fun setupClickListeners() {
        binding.navLeft.setOnClickListener {
            finish()
        }

        binding.navRight.setOnClickListener {
            saveInfo()
        }
    }

    private fun saveInfo() {
        val userInfoJson = VillageApplication.instance.getUserInfo()
        if (userInfoJson.isNullOrEmpty()) {
            Toast.makeText(this, "用户信息不存在", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val userInfo = Gson().fromJson(userInfoJson, JsonObject::class.java)
            val token = userInfo.get("token")?.asString ?: ""

            name = binding.etName.text?.toString()?.trim() ?: ""
            account = binding.etAccount.text?.toString()?.trim() ?: ""
            phone = binding.etPhone.text?.toString()?.trim() ?: ""

            val updated = JsonObject()
            updated.addProperty("name", name)
            updated.addProperty("account", account)
            updated.addProperty("phone", phone)
            updated.addProperty("token", token)

            val updatedJson = Gson().toJson(updated)
            VillageApplication.instance.saveUserInfo(updatedJson)

            Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "用户信息解析失败", Toast.LENGTH_SHORT).show()
        }
    }
}
