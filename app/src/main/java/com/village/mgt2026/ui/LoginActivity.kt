package com.village.mgt2026.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.village.mgt2026.R
import com.village.mgt2026.VillageApplication
import com.village.mgt2026.databinding.ActivityLoginBinding
import com.village.mgt2026.model.LoginRequest
import com.village.mgt2026.model.LoginResponse
import com.village.mgt2026.network.RetrofitClient
import kotlinx.coroutines.*
import com.google.gson.Gson

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var accountType = "user"
    private var isFlipping = false
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 读取上次登录类型和账号
        accountType = VillageApplication.instance.getLastLoginType()
        val savedAccount = VillageApplication.instance.getLastLoginAccount()
        if (savedAccount.isNotEmpty()) {
            binding.etAccount.setText(savedAccount)
            binding.tvClearAccount.isVisible = true
        }
        
        updateLoginTypeUI()
        setupClickListeners()
        setupAccountValidation()
    }

    private fun updateLoginTypeUI() {
        val isAdmin = accountType == "admin"
        val titleRes = if (isAdmin) R.string.admin_login else R.string.user_login
        val btnRes = if (isAdmin) R.string.admin_login else R.string.user_login
        val toggleRes = if (isAdmin) R.string.toggle_to_user else R.string.toggle_to_admin

        binding.tvFormTitle.text = getString(titleRes)
        binding.btnLogin.text = getString(btnRes)
        binding.tvToggleLogin.text = getString(toggleRes)
    }

    private fun setupClickListeners() {
        // 切换登录类型
        binding.tvToggleLogin.setOnClickListener {
            if (isFlipping) return@setOnClickListener
            isFlipping = true

            val rotateOut = ObjectAnimator.ofFloat(binding.loginForm, "rotationY", 0f, 90f)
            rotateOut.duration = 300
            rotateOut.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    accountType = if (accountType == "user") "admin" else "user"
                    VillageApplication.instance.saveLastLoginType(accountType)
                    binding.etPassword.text?.clear()
                    binding.tvError.isVisible = false
                    binding.tvError.text = ""
                    updateLoginTypeUI()

                    val rotateIn = ObjectAnimator.ofFloat(binding.loginForm, "rotationY", 90f, 0f)
                    rotateIn.duration = 300
                    rotateIn.start()
                    isFlipping = false
                }
            })
            rotateOut.start()
        }

        // 清空账号
        binding.tvClearAccount.setOnClickListener {
            binding.etAccount.text?.clear()
            binding.tvError.isVisible = false
            binding.tvError.text = ""
        }

        // 账号输入框 - 选中全部文本
        binding.etAccount.setOnClickListener {
            val text = binding.etAccount.text?.toString() ?: ""
            if (text.isNotEmpty()) {
                binding.etAccount.setSelection(0, text.length)
            }
        }

        // 登录按钮
        binding.btnLogin.setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(binding.btnLogin.windowToken, 0)
            performLogin()
        }
    }

    private fun setupAccountValidation() {
        binding.etAccount.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                validateAccount()
            }
        }

        binding.etAccount.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val text = s?.toString() ?: ""
                binding.tvClearAccount.isVisible = text.isNotEmpty()
            }
        })
    }

    private fun validateAccount() {
        val acc = binding.etAccount.text?.toString()?.trim() ?: ""
        if (acc.isEmpty()) {
            binding.tvError.isVisible = false
            return
        }

        val phoneRegex = Regex("^1[3-9]\\d{9}$")
        val idCardRegex = Regex("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$")

        val isPhone = phoneRegex.matches(acc)
        val isIdCard = idCardRegex.matches(acc)

        if (!isPhone && !isIdCard) {
            binding.tvError.text = getString(R.string.please_input_correct_format)
            binding.tvError.isVisible = true
        } else {
            binding.tvError.isVisible = false
        }
    }

    private fun performLogin() {
        val account = binding.etAccount.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString() ?: ""

        if (account.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.please_input_account_password, Toast.LENGTH_SHORT).show()
            return
        }

        val errorText = binding.tvError.text?.toString() ?: ""
        if (errorText.isNotEmpty()) {
            Toast.makeText(this, R.string.please_input_correct_format, Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.isVisible = true
        binding.btnLogin.isEnabled = false

        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.login(
                        LoginRequest(
                            account = account,
                            password = password,
                            loginType = accountType
                        )
                    )
                }

                // 检查后端是否返回了 token
                if (response.token.isNullOrEmpty()) {
                    binding.progressBar.isVisible = false
                    binding.btnLogin.isEnabled = true
                    Toast.makeText(this@LoginActivity, "登录失败：服务器未返回 token，请检查后端配置", Toast.LENGTH_LONG).show()
                    return@launch
                }

                // 保存登录信息
                val gson = Gson()
                val userInfoJson = gson.toJson(response)
                VillageApplication.instance.saveUserInfo(userInfoJson)
                VillageApplication.instance.saveToken(response.token)
                VillageApplication.instance.saveAccountType(accountType)
                VillageApplication.instance.saveLastLoginAccount(account)

                binding.progressBar.isVisible = false
                binding.btnLogin.isEnabled = true

                Toast.makeText(this@LoginActivity, R.string.login_success, Toast.LENGTH_SHORT).show()

                delay(1500)
                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                binding.progressBar.isVisible = false
                binding.btnLogin.isEnabled = true

                val msg = e.message ?: getString(R.string.login_failed)
                Toast.makeText(this@LoginActivity, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
