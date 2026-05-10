package com.village.mgt2026.ui

import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.village.mgt2026.VillageApplication
import com.village.mgt2026.databinding.FragmentUserPageBinding
import kotlin.math.roundToInt

class UserPageFragment : Fragment() {

    private var _binding: FragmentUserPageBinding? = null
    private val binding get() = _binding!!

    private var id = 0
    private var account = ""
    private var name = "用户"
    private var role = 0
    private var roleName = "普通用户"

    private var drawersAdmin = false
    private var drawersSettings = false

    private val hasAdminPermission: Boolean
        get() = role in 1..5

    private val adminActions: List<AdminAction>
        get() {
            val actions = mutableListOf<AdminAction>()
            when (role) {
                1 -> {
                    actions.add(AdminAction("manageUsers", "👥", "用户管理"))
                    actions.add(AdminAction("manageRoles", "🎭", "角色管理"))
                    actions.add(AdminAction("systemConfig", "⚙️", "系统配置"))
                    actions.add(AdminAction("dataExport", "📊", "数据导出"))
                }
                2 -> {
                    actions.add(AdminAction("manageUsers", "👥", "用户管理"))
                    actions.add(AdminAction("manageRoles", "🎭", "角色管理"))
                    actions.add(AdminAction("dataExport", "📊", "数据导出"))
                }
                3 -> {
                    actions.add(AdminAction("manageFamily", "🏠", "家庭管理"))
                    actions.add(AdminAction("manageMember", "👤", "成员管理"))
                }
                4 -> {
                    actions.add(AdminAction("manageFamily", "🏠", "家庭管理"))
                    actions.add(AdminAction("manageMember", "👤", "成员管理"))
                }
                5 -> {
                    actions.add(AdminAction("manageFamily", "🏠", "家庭管理"))
                }
            }
            return actions
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadUserInfo()
        loadSettings()
        setupClickListeners()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun loadUserInfo() {
        val userInfoJson = VillageApplication.instance.getUserInfo()
        if (userInfoJson.isNullOrEmpty()) return

        try {
            val userInfo = Gson().fromJson(userInfoJson, JsonObject::class.java)

            userInfo.get("id")?.let { if (!it.isJsonNull) id = it.asInt }
            userInfo.get("account")?.let { if (!it.isJsonNull && it.asString.isNotEmpty()) account = it.asString }
            userInfo.get("name")?.let { if (!it.isJsonNull && it.asString.isNotEmpty()) name = it.asString }
            userInfo.get("role")?.let { if (!it.isJsonNull) role = it.asInt }
            userInfo.get("roleName")?.let { if (!it.isJsonNull && it.asString.isNotEmpty()) roleName = it.asString }

            updateUserUI()
        } catch (e: Exception) {
        }
    }

    private fun loadSettings() {
        binding.switchNotification.isChecked = VillageApplication.instance.getNotificationEnabled()
    }

    private fun updateUserUI() {
        val avatarChar = if (name.isNotEmpty()) name[0].toString() else "👤"
        binding.tvAvatar.text = avatarChar
        binding.tvUserName.text = "用户名：$name"
        binding.tvAccount.text = "账号：$account"
        binding.tvRole.text = "账号类型：$roleName"
    }

    private fun setupClickListeners() {
        binding.userInfoCard.setOnClickListener {
            startActivity(Intent(requireContext(), ChangeUserInfoActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        binding.adminDrawerHeader.setOnClickListener {
            toggleDrawer("admin")
        }

        binding.settingsDrawerHeader.setOnClickListener {
            toggleDrawer("settings")
        }

        binding.switchNotification.setOnCheckedChangeListener { _, isChecked ->
            VillageApplication.instance.saveNotificationEnabled(isChecked)
        }

        binding.settingClearCache.setOnClickListener {
            showClearCacheDialog()
        }

        binding.settingAbout.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun toggleDrawer(drawerName: String) {
        when (drawerName) {
            "admin" -> {
                drawersAdmin = !drawersAdmin
                binding.adminDrawerContent.isVisible = drawersAdmin
                val rotation = if (drawersAdmin) 90f else 0f
                ObjectAnimator.ofFloat(binding.adminDrawerArrow, "rotation", rotation).apply {
                    duration = 300
                    start()
                }
                if (drawersAdmin && binding.adminActionsGrid.childCount == 0) {
                    populateAdminActions()
                }
            }
            "settings" -> {
                drawersSettings = !drawersSettings
                binding.settingsDrawerContent.isVisible = drawersSettings
                val rotation = if (drawersSettings) 90f else 0f
                ObjectAnimator.ofFloat(binding.settingsDrawerArrow, "rotation", rotation).apply {
                    duration = 300
                    start()
                }
            }
        }
    }

    private fun populateAdminActions() {
        binding.adminActionsGrid.removeAllViews()
        val actions = adminActions
        if (actions.isEmpty()) {
            binding.adminDrawer.visibility = View.GONE
            return
        }

        binding.adminDrawer.visibility = View.VISIBLE
        val columnWidth = resources.displayMetrics.widthPixels - binding.adminActionsGrid.paddingLeft - binding.adminActionsGrid.paddingRight - (2 * 16) / 2
        val rowHeight = (80f * resources.displayMetrics.density).roundToInt()

        actions.forEach { action ->
            val itemLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(16, 24, 16, 24)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = rowHeight
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
            }

            val iconView = TextView(requireContext()).apply {
                text = action.icon
                textSize = 24f
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 8)
            }

            val textView = TextView(requireContext()).apply {
                text = action.text
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(android.graphics.Color.parseColor("#333333"))
            }

            itemLayout.addView(iconView)
            itemLayout.addView(textView)
            itemLayout.setOnClickListener {
                handleAdminAction(action.key)
            }

            binding.adminActionsGrid.addView(itemLayout)
        }
    }

    private fun handleAdminAction(actionKey: String) {
        val actionNames = mapOf(
            "manageUsers" to "用户管理",
            "manageRoles" to "角色管理",
            "systemConfig" to "系统配置",
            "dataExport" to "数据导出",
            "manageFamily" to "家庭管理",
            "manageMember" to "成员管理"
        )
        val actionName = actionNames[actionKey] ?: actionKey
        Toast.makeText(requireContext(), "${actionName}功能开发中", Toast.LENGTH_SHORT).show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("确认退出")
            .setMessage("确定要退出登录吗？")
            .setPositiveButton("确定") { _, _ ->
                VillageApplication.instance.clearLoginStatus()
                Toast.makeText(requireContext(), "退出成功", Toast.LENGTH_SHORT).show()
                activity?.finish()
                startActivity(Intent(requireContext(), LoginActivity::class.java))
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showClearCacheDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("清除缓存")
            .setMessage("确定要清除本地缓存吗？")
            .setPositiveButton("确定") { _, _ ->
                Toast.makeText(requireContext(), "缓存已清除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("关于系统")
            .setMessage("智慧村民管理系统 v1.0.0\n\n为村民提供便捷的信息管理服务")
            .setPositiveButton("确定", null)
            .show()
    }

    data class AdminAction(val key: String, val icon: String, val text: String)
}
