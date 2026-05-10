package com.village.mgt2026.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.village.mgt2026.R
import com.village.mgt2026.VillageApplication
import com.village.mgt2026.databinding.FragmentMemberPageBinding
import com.village.mgt2026.model.MemberInfo
import com.village.mgt2026.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.cancel

class MemberPageFragment : Fragment() {

    private var _binding: FragmentMemberPageBinding? = null
    private val binding get() = _binding!!

    private var scope: CoroutineScope? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        scope = CoroutineScope(Dispatchers.Main + Job())
        _binding = FragmentMemberPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchMemberInfo()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        scope?.cancel()
        scope = null
    }

    private fun fetchMemberInfo() {
        val userInfoJson = VillageApplication.instance.getUserInfo()
        if (userInfoJson.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "未登录或登录信息已过期", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val userInfo = Gson().fromJson(userInfoJson, com.google.gson.JsonObject::class.java)
            val accountElement = userInfo.get("account")
            if (accountElement == null || accountElement.isJsonNull || accountElement.asString.isEmpty()) {
                Toast.makeText(requireContext(), "无法获取账号信息", Toast.LENGTH_SHORT).show()
                return
            }
            val account = accountElement.asString

            scope?.launch {
                try {
                    val response = withContext(Dispatchers.IO) {
                        RetrofitClient.apiService.getMemberList(mapOf("keyword" to account))
                    }

                    if (response.code == 200 && response.data != null && response.data.isNotEmpty()) {
                        fillFormData(response.data[0])
                        Toast.makeText(requireContext(), "信息加载成功", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), response.message ?: "查询失败", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "网络请求失败", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "用户信息解析失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fillFormData(member: MemberInfo) {
        binding.etGroup.setText(member.group_id?.toString() ?: "")
        binding.etGroupHouseholdNo.setText(member.huhao ?: "")
        binding.etHouseholder.setText("")
        binding.etHouseholdCount.setText("")
        binding.etPersonNo.setText(member.renhao ?: "")
        binding.etRelation.setText(member.household_relationship ?: "")
        binding.etFamilyPhone.setText(member.member_telephone ?: "")
        binding.etMemberName.setText(member.member_name ?: "")
        binding.etGender.setText(if (member.member_gender == 1) "男" else "女")
        binding.etIdCard.setText(member.member_IDCard ?: "")
        binding.etTelephone.setText(member.member_telephone ?: "")
        binding.etAddress.setText(member.member_address ?: "")
        binding.etNation.setText(member.member_nation ?: "")
        binding.etPoliticalStatus.setText(member.member_political_status ?: "")
        binding.etHealthStatus.setText(member.bingyizhuangkuang ?: "")
        binding.etResidence.setText(member.jiguan_addr ?: "")
        binding.etPublicSecurityNo.setText(member.social_security_card ?: "")
        binding.etPension.setText("")
        binding.etModifyDate.setText(member.update_time ?: "")
        binding.etModifyPerson.setText("")
    }
}
